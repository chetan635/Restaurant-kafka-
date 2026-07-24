package com.example.analyticsservice.repository;

import com.example.analyticsservice.entity.RestaurantStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantStatisticsRepository extends JpaRepository<RestaurantStatistics, Long> {
}
