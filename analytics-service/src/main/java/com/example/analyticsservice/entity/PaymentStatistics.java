package com.example.analyticsservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "payment_statistics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentStatistics {

    @Id
    @Column(name = "business_date")
    private LocalDate businessDate;

    @Column(name = "total_transactions", nullable = false)
    private Long totalTransactions;

    @Column(name = "success_count", nullable = false)
    private Long successCount;

    @Column(name = "failure_count", nullable = false)
    private Long failureCount;
}
