package com.restaurant.authuserservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Starts the whole application on a random port with an in-memory database
 * and calls the real HTTP endpoints (security filters included).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthFlowIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> post(String path, Object body, String token) {
        RestClient.RequestBodySpec spec = client().post().uri(path).contentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            spec = spec.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return spec.body(body).retrieve().onStatus(HttpStatusCode::isError, (request, response) -> { }).toEntity(Map.class);
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> get(String path, String token) {
        RestClient.RequestHeadersSpec<?> spec = client().get().uri(path);
        if (token != null) {
            spec = spec.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return spec.retrieve().onStatus(HttpStatusCode::isError, (request, response) -> { }).toEntity(Map.class);
    }

    private String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    @SuppressWarnings("rawtypes")
    private String loginAndGetToken(String email, String password) {
        ResponseEntity<Map> login = post("/api/auth/login", Map.of("email", email, "password", password), null);
        assertEquals(200, login.getStatusCode().value());
        Object token = login.getBody().get("token");
        assertNotNull(token);
        return token.toString();
    }

    @Test
    @SuppressWarnings("rawtypes")
    void registrationCreatesCustomerAndNeverReturnsPassword() {
        String email = uniqueEmail();
        ResponseEntity<Map> response = post("/api/auth/register",
                Map.of("fullName", "Test Customer", "email", email, "password", "password123"), null);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("CUSTOMER", response.getBody().get("role"));
        assertFalse(response.getBody().containsKey("passwordHash"));
        assertFalse(response.getBody().containsKey("password"));
    }

    @Test
    void duplicateEmailAndWrongPasswordAreRejected() {
        String email = uniqueEmail();
        Map<String, String> body = Map.of("fullName", "Test Customer", "email", email, "password", "password123");
        assertEquals(201, post("/api/auth/register", body, null).getStatusCode().value());
        assertEquals(409, post("/api/auth/register", body, null).getStatusCode().value());
        assertEquals(401, post("/api/auth/login", Map.of("email", email, "password", "wrong-password"), null)
                .getStatusCode().value());
    }

    @Test
    @SuppressWarnings("rawtypes")
    void protectedEndpointNeedsAValidToken() {
        String email = uniqueEmail();
        post("/api/auth/register", Map.of("fullName", "Test Customer", "email", email, "password", "password123"), null);
        String token = loginAndGetToken(email, "password123");

        assertEquals(401, get("/api/users/me", null).getStatusCode().value());
        ResponseEntity<Map> me = get("/api/users/me", token);
        assertEquals(200, me.getStatusCode().value());
        assertEquals(email, me.getBody().get("email"));
    }

    @Test
    void onlyAdminCanCreateStaffAccounts() {
        String customerEmail = uniqueEmail();
        post("/api/auth/register",
                Map.of("fullName", "Test Customer", "email", customerEmail, "password", "password123"), null);
        String customerToken = loginAndGetToken(customerEmail, "password123");
        String adminToken = loginAndGetToken("admin@test.local", "Admin12345");

        Map<String, String> staff = Map.of("fullName", "New Waiter", "email", uniqueEmail(),
                "password", "password123", "role", "WAITER");

        assertEquals(403, post("/api/users", staff, customerToken).getStatusCode().value());
        assertEquals(201, post("/api/users", staff, adminToken).getStatusCode().value());
    }
}
