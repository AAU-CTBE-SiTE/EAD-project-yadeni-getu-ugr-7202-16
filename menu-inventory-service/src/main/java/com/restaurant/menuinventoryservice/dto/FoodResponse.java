package com.restaurant.menuinventoryservice.dto;

import java.math.BigDecimal;

public record FoodResponse(Long id, String name, String description, BigDecimal price,
                           String imageUrl, boolean available, Long categoryId, String categoryName) {}