package com.example.restaurantservice.kafka;

import com.example.restaurantservice.events.OrderCreatedEvent;
import com.example.restaurantservice.service.RestaurantOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedConsumer {

    private final RestaurantOrderService restaurantOrderService;

    @KafkaListener(
            topics = "orders",
            groupId = "restaurant-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(OrderCreatedEvent event) {
        log.info("OrderCreatedEvent received: {}", event);
        try {
            restaurantOrderService.processOrder(event);
        } catch (Exception e) {
            log.error("Error processing OrderCreatedEvent for order ID: {}", event.getOrderId(), e);
            // In a real production setup, we can throw e to trigger retry,
            // or route to a dead letter queue (DLQ) if it's a poison pill.
        }
    }
}
