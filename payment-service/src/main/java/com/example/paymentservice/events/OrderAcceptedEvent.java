package com.example.paymentservice.events;

import lombok.*;

import java.math.BigDecimal;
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
    private BigDecimal totalAmount;
    private Integer estimatedPreparationTime;
    private Instant acceptedAt;
}
