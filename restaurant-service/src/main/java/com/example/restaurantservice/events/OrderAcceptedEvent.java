package com.example.restaurantservice.events;

import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAcceptedEvent {
    private String eventId;
    private Long orderId;
    private Long restaurantId;
    private Long customerId;
    private java.math.BigDecimal totalAmount;
    private Integer estimatedPreparationTime; // in minutes
    private Instant acceptedAt;
}
