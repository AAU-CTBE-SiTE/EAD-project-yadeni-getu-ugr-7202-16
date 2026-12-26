package com.restaurant.orderservice.dto;

import com.restaurant.orderservice.model.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, OrderStatus status, Long tableId, Integer tableNumber,
                            Long customerId, Long createdBy, BigDecimal total,
                            LocalDateTime createdAt, List<OrderItemResponse> items) {}