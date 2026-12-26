package com.restaurant.orderservice.dto;

import com.restaurant.orderservice.model.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record PaymentRequest(@NotNull PaymentMethod method, @PositiveOrZero BigDecimal discount) {}