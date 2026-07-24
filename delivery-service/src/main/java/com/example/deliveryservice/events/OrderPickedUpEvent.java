package com.example.deliveryservice.events;

import lombok.*;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPickedUpEvent {
    private String eventId;
    private Long orderId;
    private Instant pickedUpAt;
}
