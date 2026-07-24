package com.example.paymentservice.kafka;

import com.example.paymentservice.events.OrderAcceptedEvent;
import com.example.paymentservice.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestaurantOrderConsumer {

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "restaurant-orders",
            groupId = "payment-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(OrderAcceptedEvent event) {
        log.info("OrderAcceptedEvent received for payment processing: {}", event);
        try {
            paymentService.processPayment(event);
        } catch (Exception e) {
            log.error("Error processing OrderAcceptedEvent for order ID: {}", event.getOrderId(), e);
        }
    }
}
