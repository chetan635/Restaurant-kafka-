package com.example.analyticsservice.repository;

import com.example.analyticsservice.entity.AnalyticsSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface AnalyticsSummaryRepository extends JpaRepository<AnalyticsSummary, LocalDate> {
}
