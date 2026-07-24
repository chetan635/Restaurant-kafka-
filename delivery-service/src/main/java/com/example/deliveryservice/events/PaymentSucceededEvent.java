package com.example.deliveryservice.events;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentSucceededEvent {
    private String eventId;
    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private BigDecimal amount;
    private String transactionId;
    private Instant paidAt;
}
