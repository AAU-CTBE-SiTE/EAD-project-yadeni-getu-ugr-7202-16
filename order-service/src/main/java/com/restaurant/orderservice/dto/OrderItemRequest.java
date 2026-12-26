package com.restaurant.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(@NotNull Long foodId, @Min(value = 1, message = "must be at least 1") int quantity) {}