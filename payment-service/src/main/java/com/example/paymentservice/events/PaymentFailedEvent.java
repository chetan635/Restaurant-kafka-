package com.example.paymentservice.events;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentFailedEvent {
    private String eventId;
    private Long orderId;
    private Long customerId;
    private BigDecimal amount;
    private String reason;
    private Instant failedAt;
}
