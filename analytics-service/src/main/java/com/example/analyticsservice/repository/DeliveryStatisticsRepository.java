package com.example.analyticsservice.repository;

import com.example.analyticsservice.entity.DeliveryStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface DeliveryStatisticsRepository extends JpaRepository<DeliveryStatistics, LocalDate> {
}
