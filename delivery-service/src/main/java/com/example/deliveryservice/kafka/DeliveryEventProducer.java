package com.example.deliveryservice.kafka;

import com.example.deliveryservice.events.DeliveryAssignedEvent;
import com.example.deliveryservice.events.OrderDeliveredEvent;
import com.example.deliveryservice.events.OrderPickedUpEvent;
import com.example.deliveryservice.events.OutForDeliveryEvent;
import com.example.deliveryservice.exception.KafkaPublishException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeliveryEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "deliveries";

    public void publishDeliveryAssigned(DeliveryAssignedEvent event) {
        log.info("Publishing DeliveryAssignedEvent for order: {}", event.getOrderId());
        publish(event.getOrderId().toString(), event);
    }

    public void publishOrderPickedUp(OrderPickedUpEvent event) {
        log.info("Publishing OrderPickedUpEvent for order: {}", event.getOrderId());
        publish(event.getOrderId().toString(), event);
    }

    public void publishOutForDelivery(OutForDeliveryEvent event) {
        log.info("Publishing OutForDeliveryEvent for order: {}", event.getOrderId());
        publish(event.getOrderId().toString(), event);
    }

    public void publishOrderDelivered(OrderDeliveredEvent event) {
        log.info("Publishing OrderDeliveredEvent for order: {}", event.getOrderId());
        publish(event.getOrderId().toString(), event);
    }

    private void publish(String key, Object event) {
        try {
            kafkaTemplate.send(TOPIC, key, event).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Failed to publish event to topic {}", TOPIC, e);
            throw new KafkaPublishException("Failed to publish delivery lifecycle event to Kafka", e);
        }
    }
}
