package com.example.restaurantservice.events;

import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRejectedEvent {
    private String eventId;
    private Long orderId;
    private Long restaurantId;
    private String rejectionReason;
    private Instant rejectedAt;
}
