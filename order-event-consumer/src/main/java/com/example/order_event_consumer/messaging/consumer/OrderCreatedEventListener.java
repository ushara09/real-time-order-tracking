package com.example.order_event_consumer.messaging.consumer;

import com.example.order_event_consumer.event.OrderCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedEventListener {
    @KafkaListener(
            topics = "order.created",
            groupId = "order-event-consumers"
    )
    public void handleOrderCreated(OrderCreatedEvent event) {

        System.out.println("📦 Order Created Event Received");
        System.out.println("Order ID: " + event.getOrderId());
        System.out.println("Customer ID: " + event.getCustomerId());
        System.out.println("Amount: " + event.getTotalAmount());
        System.out.println("Status: " + event.getStatus());
    }
}
