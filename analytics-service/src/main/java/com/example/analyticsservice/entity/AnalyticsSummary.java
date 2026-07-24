package com.example.analyticsservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "analytics_summary")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsSummary {

    @Id
    @Column(name = "business_date")
    private LocalDate businessDate;

    @Column(name = "total_orders", nullable = false)
    private Long totalOrders;

    @Column(name = "accepted_orders", nullable = false)
    private Long acceptedOrders;

    @Column(name = "rejected_orders", nullable = false)
    private Long rejectedOrders;

    @Column(name = "successful_payments", nullable = false)
    private Long successfulPayments;

    @Column(name = "failed_payments", nullable = false)
    private Long failedPayments;

    @Column(name = "revenue", nullable = false)
    private BigDecimal revenue;

    @Column(name = "completed_deliveries", nullable = false)
    private Long completedDeliveries;

    @Column(name = "avg_delivery_time", nullable = false)
    private Double avgDeliveryTime; // in minutes
}
