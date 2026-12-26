package com.restaurant.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateOrderRequest(Long tableId, Long customerId,
                                 @NotEmpty @Valid List<OrderItemRequest> items) {}