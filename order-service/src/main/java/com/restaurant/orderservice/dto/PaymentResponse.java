package com.restaurant.orderservice.dto;

import com.restaurant.orderservice.model.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(Long orderId, BigDecimal subtotal, BigDecimal discount, BigDecimal tax,
                              BigDecimal finalAmount, PaymentMethod method, LocalDateTime paidAt) {}