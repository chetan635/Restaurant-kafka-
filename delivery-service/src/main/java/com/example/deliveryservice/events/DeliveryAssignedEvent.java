package com.example.deliveryservice.events;

import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryAssignedEvent {
    private String eventId;
    private Long orderId;
    private Long partnerId;
    private Instant assignedAt;
}
