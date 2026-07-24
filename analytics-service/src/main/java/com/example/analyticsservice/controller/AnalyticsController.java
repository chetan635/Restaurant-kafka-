package com.example.analyticsservice.controller;

import com.example.analyticsservice.entity.AnalyticsSummary;
import com.example.analyticsservice.entity.DeliveryStatistics;
import com.example.analyticsservice.entity.PaymentStatistics;
import com.example.analyticsservice.entity.RestaurantStatistics;
import com.example.analyticsservice.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = analyticsService.getDashboardData();
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/orders")
    public ResponseEntity<List<AnalyticsSummary>> getDailyOrders() {
        List<AnalyticsSummary> orders = analyticsService.getDailyOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentStatistics>> getDailyPayments() {
        List<PaymentStatistics> payments = analyticsService.getDailyPayments();
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantStatistics>> getRestaurantStats() {
        List<RestaurantStatistics> stats = analyticsService.getRestaurantStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/delivery")
    public ResponseEntity<List<DeliveryStatistics>> getDeliveryStats() {
        List<DeliveryStatistics> stats = analyticsService.getDeliveryStats();
        return ResponseEntity.ok(stats);
    }
}
