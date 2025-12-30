package com.example.order_event_consumer.domain;

public enum OrderStatus {
    CREATED,
    CONFIRMED,
    PREPARING,
    READY,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus nextStatus) {

        return switch (this) {
            case CREATED -> nextStatus == CONFIRMED || nextStatus == CANCELLED;
            case CONFIRMED -> nextStatus == PREPARING || nextStatus == CANCELLED;
            case PREPARING -> nextStatus == READY || nextStatus == CANCELLED;
            case READY -> nextStatus == DELIVERED;
            case DELIVERED, CANCELLED -> false;
            default -> false;
        };
    }



    }
