package com.example.order_event_consumer.service;

import com.example.order_event_consumer.domain.OrderStatus;
import com.example.order_event_consumer.entity.Order;
import com.example.order_event_consumer.event.OrderStatusUpdatedEvent;
import com.example.order_event_consumer.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OrderStatusService {
    private final OrderRepository orderRepository;

    public OrderStatusService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderStatusUpdatedEvent updateStatus(
            Long orderId,
            OrderStatus newStatus,
            String updatedBy) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalStateException("Order not found: " + orderId));

        OrderStatus currentStatus = order.getStatus();

        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus);
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());

        orderRepository.save(order);

        return new OrderStatusUpdatedEvent(
                orderId,
                currentStatus,
                newStatus,
                Instant.now(),
                updatedBy
        );
    }
}
