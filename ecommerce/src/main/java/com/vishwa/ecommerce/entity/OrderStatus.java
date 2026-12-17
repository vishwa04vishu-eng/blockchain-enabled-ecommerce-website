package com.vishwa.ecommerce.entity;

public enum OrderStatus {
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    // The single place that defines which status changes are legal
    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case CONFIRMED -> next == SHIPPED || next == CANCELLED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}