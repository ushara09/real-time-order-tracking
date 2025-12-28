package com.example.order_service.service;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.exception.OrderNotFoundException;
import com.example.order_service.messaging.producer.OrderEventProducer;
import com.example.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer eventProducer;

    public OrderService(OrderRepository orderRepository, OrderEventProducer eventProducer) {
        this.orderRepository = orderRepository;
        this.eventProducer = eventProducer;
    }

    public Order createOrder(OrderRequest request){
        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setTotalAmount(request.getTotalAmount());
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event =  new OrderCreatedEvent();
        event.setOrderId(order.getId());
        event.setTotalAmount(order.getTotalAmount());
        event.setStatus(order.getStatus());
        event.setCustomerId(order.getCustomerId());
        event.setCreatedAt(Instant.now());
        eventProducer.sendOrderCreatedEvent(event);

        return savedOrder;
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));
    }


}
