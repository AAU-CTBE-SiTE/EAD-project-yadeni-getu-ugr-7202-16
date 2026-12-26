package com.restaurant.orderservice.dto;

public record FoodInfo(Long id, String name, java.math.BigDecimal price, boolean available) {}