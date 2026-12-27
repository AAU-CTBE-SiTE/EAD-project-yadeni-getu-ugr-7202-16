package com.restaurant.aiservice.client;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class ServiceClient {

    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    public ServiceClient(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(2))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public String get(String serviceId, String path, Map<String, Object> query, String token) {
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
        if (instances.isEmpty()) {
            return "{\"error\":\"" + serviceId + " is not available\"}";
        }
        UriComponentsBuilder builder = UriComponentsBuilder.fromUri(instances.get(0).getUri()).path(path);
        query.forEach((key, value) -> {
            if (value != null && !value.toString().isBlank()) {
                builder.queryParam(key, value);
            }
        });
        URI uri = builder.build().encode().toUri();
        try {
            return restClient.get().uri(uri)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException ex) {
            return "{\"error\":\"" + serviceId + " returned status " + ex.getStatusCode().value() + "\"}";
        } catch (RestClientException ex) {
            return "{\"error\":\"" + serviceId + " did not respond\"}";
        }
    }
}