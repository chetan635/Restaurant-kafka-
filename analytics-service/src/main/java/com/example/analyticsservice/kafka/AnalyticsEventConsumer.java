package com.example.analyticsservice.kafka;

import com.example.analyticsservice.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AnalyticsEventConsumer {

    private final AnalyticsService analyticsService;

    @KafkaListener(
            topics = {"orders", "restaurant-orders", "payments", "deliveries"},
            groupId = "analytics-service-group"
    )
    public void consume(String jsonPayload) {
        log.info("Event received in Analytics Service: {}", jsonPayload);
        try {
            analyticsService.processEvent(jsonPayload);
        } catch (Exception e) {
            log.error("Failed to process Kafka event in Analytics Service: {}", jsonPayload, e);
        }
    }
}
