package com.restaurant.orderservice.model;

public enum OrderStatus {
    PENDING, CONFIRMED, PREPARING, READY, SERVED, PAID, CANCELLED;

    public boolean canMoveTo(OrderStatus next) {
        return switch (this) {
            case PENDING -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == PREPARING || next == CANCELLED;
            case PREPARING -> next == READY;
            case READY -> next == SERVED;
            case SERVED -> next == PAID;
            case PAID, CANCELLED -> false;
        };
    }
}