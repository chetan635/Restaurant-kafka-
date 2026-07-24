package com.example.analyticsservice.service;

import com.example.analyticsservice.entity.AnalyticsSummary;
import com.example.analyticsservice.entity.DeliveryStatistics;
import com.example.analyticsservice.entity.PaymentStatistics;
import com.example.analyticsservice.entity.RestaurantStatistics;
import com.example.analyticsservice.repository.AnalyticsSummaryRepository;
import com.example.analyticsservice.repository.DeliveryStatisticsRepository;
import com.example.analyticsservice.repository.PaymentStatisticsRepository;
import com.example.analyticsservice.repository.RestaurantStatisticsRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final AnalyticsSummaryRepository summaryRepository;
    private final RestaurantStatisticsRepository restaurantRepository;
    private final PaymentStatisticsRepository paymentRepository;
    private final DeliveryStatisticsRepository deliveryRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void processEvent(String jsonPayload) {
        try {
            Map<String, Object> eventMap = objectMapper.readValue(jsonPayload, new TypeReference<Map<String, Object>>() {});
            String eventType = (String) eventMap.get("eventType");
            LocalDate today = LocalDate.now();

            // 1. OrderCreatedEvent
            if ("ORDER_CREATED".equals(eventType)) {
                log.info("Metric updated: Processing OrderCreatedEvent");
                AnalyticsSummary summary = getOrCreateSummary(today);
                summary.setTotalOrders(summary.getTotalOrders() + 1);
                summaryRepository.save(summary);
            }
            // 2. OrderAcceptedEvent (has estimatedPreparationTime and acceptedAt)
            else if (eventMap.containsKey("estimatedPreparationTime") && eventMap.containsKey("acceptedAt")) {
                log.info("Metric updated: Processing OrderAcceptedEvent");
                AnalyticsSummary summary = getOrCreateSummary(today);
                summary.setAcceptedOrders(summary.getAcceptedOrders() + 1);
                summaryRepository.save(summary);

                Long restaurantId = parseLong(eventMap.get("restaurantId"));
                if (restaurantId != null) {
                    RestaurantStatistics stats = getOrCreateRestaurantStats(restaurantId);
                    stats.setTotalOrders(stats.getTotalOrders() + 1);
                    restaurantRepository.save(stats);
                }
            }
            // 3. OrderRejectedEvent (has rejectionReason and rejectedAt)
            else if (eventMap.containsKey("rejectionReason") && eventMap.containsKey("rejectedAt")) {
                log.info("Metric updated: Processing OrderRejectedEvent");
                AnalyticsSummary summary = getOrCreateSummary(today);
                summary.setRejectedOrders(summary.getRejectedOrders() + 1);
                summaryRepository.save(summary);
            }
            // 4. PaymentSucceededEvent (has transactionId and paidAt)
            else if (eventMap.containsKey("transactionId") && eventMap.containsKey("paidAt")) {
                log.info("Metric updated: Processing PaymentSucceededEvent");
                BigDecimal amount = parseBigDecimal(eventMap.get("amount"));

                AnalyticsSummary summary = getOrCreateSummary(today);
                summary.setSuccessfulPayments(summary.getSuccessfulPayments() + 1);
                summary.setRevenue(summary.getRevenue().add(amount));
                summaryRepository.save(summary);

                PaymentStatistics payStats = getOrCreatePaymentStats(today);
                payStats.setTotalTransactions(payStats.getTotalTransactions() + 1);
                payStats.setSuccessCount(payStats.getSuccessCount() + 1);
                paymentRepository.save(payStats);

                Long restaurantId = parseLong(eventMap.get("restaurantId"));
                if (restaurantId != null) {
                    RestaurantStatistics restStats = getOrCreateRestaurantStats(restaurantId);
                    restStats.setRevenue(restStats.getRevenue().add(amount));
                    restaurantRepository.save(restStats);
                }
            }
            // 5. PaymentFailedEvent (has reason and failedAt)
            else if (eventMap.containsKey("reason") && eventMap.containsKey("failedAt")) {
                log.info("Metric updated: Processing PaymentFailedEvent");
                AnalyticsSummary summary = getOrCreateSummary(today);
                summary.setFailedPayments(summary.getFailedPayments() + 1);
                summaryRepository.save(summary);

                PaymentStatistics payStats = getOrCreatePaymentStats(today);
                payStats.setTotalTransactions(payStats.getTotalTransactions() + 1);
                payStats.setFailureCount(payStats.getFailureCount() + 1);
                paymentRepository.save(payStats);
            }
            // 6. OrderDeliveredEvent (has deliveredAt)
            else if (eventMap.containsKey("deliveredAt")) {
                log.info("Metric updated: Processing OrderDeliveredEvent");
                double simulatedDeliveryTime = 25.0 + (Math.random() * 15.0); // Simulate delivery duration between 25-40 mins

                AnalyticsSummary summary = getOrCreateSummary(today);
                long newCompletedCount = summary.getCompletedDeliveries() + 1;
                double currentAvg = summary.getAvgDeliveryTime();
                double newAvg = ((currentAvg * (newCompletedCount - 1)) + simulatedDeliveryTime) / newCompletedCount;
                
                summary.setCompletedDeliveries(newCompletedCount);
                summary.setAvgDeliveryTime(newAvg);
                summaryRepository.save(summary);

                DeliveryStatistics delStats = getOrCreateDeliveryStats(today);
                long delCompletedCount = delStats.getCompletedDeliveries() + 1;
                double delAvg = delStats.getAvgDeliveryMinutes();
                double newDelAvg = ((delAvg * (delCompletedCount - 1)) + simulatedDeliveryTime) / delCompletedCount;

                delStats.setCompletedDeliveries(delCompletedCount);
                delStats.setAvgDeliveryMinutes(newDelAvg);
                deliveryRepository.save(delStats);
            }

        } catch (Exception e) {
            log.error("Failed to parse and process event in Analytics Service", e);
        }
    }

    private AnalyticsSummary getOrCreateSummary(LocalDate date) {
        return summaryRepository.findById(date).orElseGet(() -> AnalyticsSummary.builder()
                .businessDate(date)
                .totalOrders(0L)
                .acceptedOrders(0L)
                .rejectedOrders(0L)
                .successfulPayments(0L)
                .failedPayments(0L)
                .revenue(BigDecimal.ZERO)
                .completedDeliveries(0L)
                .avgDeliveryTime(0.0)
                .build());
    }

    private RestaurantStatistics getOrCreateRestaurantStats(Long restaurantId) {
        return restaurantRepository.findById(restaurantId).orElseGet(() -> RestaurantStatistics.builder()
                .restaurantId(restaurantId)
                .restaurantName("Restaurant #" + restaurantId)
                .totalOrders(0L)
                .revenue(BigDecimal.ZERO)
                .build());
    }

    private PaymentStatistics getOrCreatePaymentStats(LocalDate date) {
        return paymentRepository.findById(date).orElseGet(() -> PaymentStatistics.builder()
                .businessDate(date)
                .totalTransactions(0L)
                .successCount(0L)
                .failureCount(0L)
                .build());
    }

    private DeliveryStatistics getOrCreateDeliveryStats(LocalDate date) {
        return deliveryRepository.findById(date).orElseGet(() -> DeliveryStatistics.builder()
                .businessDate(date)
                .avgDeliveryMinutes(0.0)
                .completedDeliveries(0L)
                .build());
    }

    // Dashboard APIs support
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardData() {
        log.info("Dashboard request served");
        LocalDate today = LocalDate.now();
        AnalyticsSummary summary = getOrCreateSummary(today);

        Map<String, Object> data = new HashMap<>();
        data.put("date", today.toString());
        data.put("totalOrders", summary.getTotalOrders());
        data.put("acceptedOrders", summary.getAcceptedOrders());
        data.put("rejectedOrders", summary.getRejectedOrders());
        data.put("revenue", summary.getRevenue());
        data.put("successfulPayments", summary.getSuccessfulPayments());
        data.put("failedPayments", summary.getFailedPayments());
        data.put("completedDeliveries", summary.getCompletedDeliveries());
        data.put("avgDeliveryMinutes", summary.getAvgDeliveryTime());
        return data;
    }

    @Transactional(readOnly = true)
    public List<AnalyticsSummary> getDailyOrders() {
        return summaryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<PaymentStatistics> getDailyPayments() {
        return paymentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<RestaurantStatistics> getRestaurantStats() {
        return restaurantRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<DeliveryStatistics> getDeliveryStats() {
        return deliveryRepository.findAll();
    }

    private Long parseLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        try {
            return Long.parseLong(obj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        if (obj instanceof Number) {
            return new BigDecimal(obj.toString());
        }
        try {
            return new BigDecimal(obj.toString());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
