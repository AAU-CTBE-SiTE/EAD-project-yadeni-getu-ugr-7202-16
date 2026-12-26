package com.restaurant.orderservice.client;

import com.restaurant.orderservice.dto.FoodInfo;
import com.restaurant.orderservice.exception.ResourceNotFoundException;
import com.restaurant.orderservice.exception.ServiceUnavailableException;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class MenuClient {

    private final RestClient restClient;

    public MenuClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://menu-inventory-service").build();
    }

    public FoodInfo getFood(Long foodId, String token) {
        try {
            return restClient.get()
                    .uri("/api/foods/{id}", foodId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new ResourceNotFoundException("Food " + foodId + " not found");
                    })
                    .body(FoodInfo.class);
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("Menu service is unavailable, please try again later");
        }
    }
}