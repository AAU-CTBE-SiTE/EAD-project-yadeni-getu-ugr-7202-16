package com.restaurant.orderservice.dto;

import java.math.BigDecimal;

public record OrderItemResponse(Long foodId, String foodName, BigDecimal unitPrice, int quantity, BigDecimal subtotal) {}