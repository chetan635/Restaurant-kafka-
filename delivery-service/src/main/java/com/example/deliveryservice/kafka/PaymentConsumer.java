package com.example.deliveryservice.kafka;

import com.example.deliveryservice.events.PaymentSucceededEvent;
import com.example.deliveryservice.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentConsumer {

    private final DeliveryService deliveryService;

    @KafkaListener(
            topics = "payments",
            groupId = "delivery-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(PaymentSucceededEvent event) {
        log.info("PaymentSucceededEvent received for delivery processing: {}", event);
        try {
            deliveryService.processDelivery(event);
        } catch (Exception e) {
            log.error("Error processing PaymentSucceededEvent for order ID: {}", event.getOrderId(), e);
        }
    }
}
