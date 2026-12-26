package com.restaurant.orderservice.dto;

import jakarta.validation.constraints.Min;

public record TableRequest(@Min(1) int number, @Min(1) int capacity) {}