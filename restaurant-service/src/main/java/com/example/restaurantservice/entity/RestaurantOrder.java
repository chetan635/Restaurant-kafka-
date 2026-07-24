package com.example.restaurantservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "restaurant_orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantOrder {

    @Id
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RestaurantOrderStatus status;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;
}
