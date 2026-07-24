package com.example.notificationservice.kafka;

import com.example.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = {"orders", "restaurant-orders", "payments", "deliveries"},
            groupId = "notification-service-group"
    )
    public void consume(String jsonPayload) {
        log.info("Notification Service received Kafka message: {}", jsonPayload);
        try {
            notificationService.processEvent(jsonPayload);
        } catch (Exception e) {
            log.error("Failed to process event for notifications: {}", jsonPayload, e);
        }
    }
}
