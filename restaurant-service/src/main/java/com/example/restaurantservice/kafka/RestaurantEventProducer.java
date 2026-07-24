package com.example.restaurantservice.kafka;

import com.example.restaurantservice.events.OrderAcceptedEvent;
import com.example.restaurantservice.events.OrderRejectedEvent;
import com.example.restaurantservice.exception.KafkaPublishException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestaurantEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "restaurant-orders";

    public void publishOrderAccepted(OrderAcceptedEvent event) {
        log.info("Publishing OrderAcceptedEvent for order: {}", event.getOrderId());
        try {
            kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("OrderAcceptedEvent published: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to publish OrderAcceptedEvent for order: {}", event.getOrderId(), e);
            throw new KafkaPublishException("Failed to publish OrderAcceptedEvent to Kafka", e);
        }
    }

    public void publishOrderRejected(OrderRejectedEvent event) {
        log.info("Publishing OrderRejectedEvent for order: {}", event.getOrderId());
        try {
            kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("OrderRejectedEvent published: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to publish OrderRejectedEvent for order: {}", event.getOrderId(), e);
            throw new KafkaPublishException("Failed to publish OrderRejectedEvent to Kafka", e);
        }
    }
}
