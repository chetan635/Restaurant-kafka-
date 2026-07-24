package com.example.analyticsservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "delivery_statistics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryStatistics {

    @Id
    @Column(name = "business_date")
    private LocalDate businessDate;

    @Column(name = "avg_delivery_minutes", nullable = false)
    private Double avgDeliveryMinutes;

    @Column(name = "completed_deliveries", nullable = false)
    private Long completedDeliveries;
}
