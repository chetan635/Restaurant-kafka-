package com.example.paymentservice.kafka;

import com.example.paymentservice.events.PaymentFailedEvent;
import com.example.paymentservice.events.PaymentSucceededEvent;
import com.example.paymentservice.exception.KafkaPublishException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "payments";

    public void publishPaymentSucceeded(PaymentSucceededEvent event) {
        log.info("Publishing PaymentSucceededEvent for order: {}", event.getOrderId());
        try {
            kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("PaymentSucceededEvent published: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to publish PaymentSucceededEvent for order: {}", event.getOrderId(), e);
            throw new KafkaPublishException("Failed to publish PaymentSucceededEvent to Kafka", e);
        }
    }

    public void publishPaymentFailed(PaymentFailedEvent event) {
        log.info("Publishing PaymentFailedEvent for order: {}", event.getOrderId());
        try {
            kafkaTemplate.send(TOPIC, event.getOrderId().toString(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("PaymentFailedEvent published: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to publish PaymentFailedEvent for order: {}", event.getOrderId(), e);
            throw new KafkaPublishException("Failed to publish PaymentFailedEvent to Kafka", e);
        }
    }
}
