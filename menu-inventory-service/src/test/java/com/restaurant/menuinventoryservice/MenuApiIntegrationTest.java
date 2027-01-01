package com.restaurant.menuinventoryservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Starts the whole application on a random port with an in-memory database
 * (the sample menu is seeded on start-up) and calls the real HTTP endpoints.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MenuApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> get(String path) {
        return client().get().uri(path).retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> { })
                .toEntity(Map.class);
    }

    @Test
    @SuppressWarnings("rawtypes")
    void menuCanBeSearchedByNameWithoutLoggingIn() {
        ResponseEntity<Map> found = get("/api/foods?name=pizza");
        assertEquals(200, found.getStatusCode().value());
        List content = (List) found.getBody().get("content");
        assertEquals(1, content.size());
        assertEquals("Pizza", ((Map) content.get(0)).get("name"));

        ResponseEntity<Map> none = get("/api/foods?name=nothing-like-this");
        assertEquals(200, none.getStatusCode().value());
        assertEquals(0, ((List) none.getBody().get("content")).size());
    }

    @Test
    @SuppressWarnings("rawtypes")
    void categoriesArePublicAndSeeded() {
        ResponseEntity<List> response = client().get().uri("/api/categories").retrieve().toEntity(List.class);
        assertEquals(200, response.getStatusCode().value());
        assertFalse(response.getBody().isEmpty());
    }

    @Test
    void missingFoodReturns404AndWritingNeedsLogin() {
        assertEquals(404, get("/api/foods/999999").getStatusCode().value());

        int status = client().post().uri("/api/foods").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("name", "X", "price", 10, "available", true, "categoryId", 1))
                .retrieve().onStatus(HttpStatusCode::isError, (request, response) -> { })
                .toBodilessEntity().getStatusCode().value();
        assertEquals(401, status);
    }
}