package com.restaurant.orderservice.dto;

import com.restaurant.orderservice.model.TableStatus;

public record TableResponse(Long id, int number, int capacity, TableStatus status) {}