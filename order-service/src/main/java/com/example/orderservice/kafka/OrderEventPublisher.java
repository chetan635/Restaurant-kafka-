package com.example.orderservice.kafka;

import com.example.orderservice.events.OrderCreatedEvent;
import com.example.orderservice.exception.KafkaPublishException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("Publishing event: {}", event);
        try {
            kafkaTemplate.send("orders", event.getOrderId().toString(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("Event published: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to publish order created event for order id {}", event.getOrderId(), e);
            throw new KafkaPublishException("Failed to publish order creation event to Kafka", e);
        }
    }
}
