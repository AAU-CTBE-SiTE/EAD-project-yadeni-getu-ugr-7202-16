package com.restaurant.orderservice.model;

import org.junit.jupiter.api.Test;

import static com.restaurant.orderservice.model.OrderStatus.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @Test
    void normalFlowIsAllowedStepByStep() {
        assertTrue(PENDING.canMoveTo(CONFIRMED));
        assertTrue(CONFIRMED.canMoveTo(PREPARING));
        assertTrue(PREPARING.canMoveTo(READY));
        assertTrue(READY.canMoveTo(SERVED));
        assertTrue(SERVED.canMoveTo(PAID));
    }

    @Test
    void stepsCannotBeSkippedOrReversed() {
        assertFalse(PENDING.canMoveTo(PREPARING));
        assertFalse(CONFIRMED.canMoveTo(READY));
        assertFalse(SERVED.canMoveTo(READY));
        assertFalse(PAID.canMoveTo(SERVED));
    }

    @Test
    void ordersCanOnlyBeCancelledBeforePreparationStarts() {
        assertTrue(PENDING.canMoveTo(CANCELLED));
        assertTrue(CONFIRMED.canMoveTo(CANCELLED));
        assertFalse(PREPARING.canMoveTo(CANCELLED));
        assertFalse(READY.canMoveTo(CANCELLED));
        assertFalse(SERVED.canMoveTo(CANCELLED));
    }

    @Test
    void paidAndCancelledOrdersAreFinal() {
        for (OrderStatus target : OrderStatus.values()) {
            assertFalse(PAID.canMoveTo(target));
            assertFalse(CANCELLED.canMoveTo(target));
        }
    }
}
