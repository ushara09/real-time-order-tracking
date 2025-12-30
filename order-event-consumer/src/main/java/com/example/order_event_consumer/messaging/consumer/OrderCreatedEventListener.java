package com.example.order_event_consumer.messaging.consumer;

import com.example.order_event_consumer.domain.OrderStatus;
import com.example.order_event_consumer.event.OrderCreatedEvent;
import com.example.order_event_consumer.event.OrderStatusUpdatedEvent;
import com.example.order_event_consumer.service.OrderStatusService;
import org.slf4j.Logger;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedEventListener {

    private final OrderStatusService orderStatusService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderCreatedEventListener(
            OrderStatusService orderStatusService,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.orderStatusService = orderStatusService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "order.created",
            groupId = "order-event-consumers"
    )
    public void handleOrderCreated(OrderCreatedEvent event) {

        try {
            OrderStatusUpdatedEvent statusEvent =
                    orderStatusService.updateStatus(
                            event.getOrderId(),
                            OrderStatus.CONFIRMED,
                            "order-created-listener"
                    );

            kafkaTemplate.send("order.status.updated", statusEvent);
        }catch (IllegalStateException ex){
            System.out.println("Skipping order " + event.getOrderId() + " due to invalid transition: " + ex.getMessage());
        }


//        System.out.println("📦 Order Created Event Received");
//        System.out.println("Order ID: " + event.getOrderId());
//        System.out.println("Customer ID: " + event.getCustomerId());
//        System.out.println("Amount: " + event.getTotalAmount());
//        System.out.println("Status: " + event.getStatus());
    }
}
