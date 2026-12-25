package com.restaurant.menuinventoryservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record FoodRequest(
        @NotBlank String name,
        String description,
        @NotNull @DecimalMin(value = "0.01", message = "must be greater than 0") BigDecimal price,
        String imageUrl,
        boolean available,
        @NotNull Long categoryId
) {}