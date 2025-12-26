package com.example.order_service.event;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class OrderCreatedEvent {
    private Long orderId;
    private String customerId;
    private BigDecimal totalAmount;
    private String status;
    private Instant createdAt;
}
