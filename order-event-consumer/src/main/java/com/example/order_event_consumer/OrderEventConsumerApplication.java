package com.example.order_event_consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class OrderEventConsumerApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderEventConsumerApplication.class, args);
	}

}
