package com.example.notificationservice.service;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.entity.NotificationChannel;
import com.example.notificationservice.entity.NotificationStatus;
import com.example.notificationservice.repository.NotificationRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void processEvent(String jsonPayload) {
        try {
            Map<String, Object> eventMap = objectMapper.readValue(jsonPayload, new TypeReference<Map<String, Object>>() {});
            
            Long orderId = parseLong(eventMap.get("orderId"));
            Long customerId = parseLong(eventMap.get("customerId"));
            String eventType = (String) eventMap.get("eventType");
            
            if (orderId == null) {
                log.warn("Discarding malformed event with no orderId: {}", jsonPayload);
                return;
            }

            String message = null;
            String resolvedEventType = "UNKNOWN";

            // Classify Event Types
            if ("ORDER_CREATED".equals(eventType)) {
                resolvedEventType = "ORDER_CREATED";
                message = "Dear Customer, your order #" + orderId + " has been created successfully.";
            } 
            else if (eventMap.containsKey("estimatedPreparationTime") && eventMap.containsKey("acceptedAt")) {
                resolvedEventType = "ORDER_ACCEPTED";
                message = "Dear Customer, your order #" + orderId + " has been accepted by the restaurant. Estimated preparation time: " 
                        + eventMap.get("estimatedPreparationTime") + " mins.";
            } 
            else if (eventMap.containsKey("rejectionReason") && eventMap.containsKey("rejectedAt")) {
                resolvedEventType = "ORDER_REJECTED";
                message = "Dear Customer, your order #" + orderId + " has been rejected. Reason: " + eventMap.get("rejectionReason");
            } 
            else if (eventMap.containsKey("transactionId") && eventMap.containsKey("paidAt")) {
                resolvedEventType = "PAYMENT_SUCCEEDED";
                message = "Dear Customer, your payment of amount " + eventMap.get("amount") + " for order #" + orderId + " was successful. Transaction ID: " + eventMap.get("transactionId");
            } 
            else if (eventMap.containsKey("reason") && eventMap.containsKey("failedAt")) {
                resolvedEventType = "PAYMENT_FAILED";
                message = "Dear Customer, payment for your order #" + orderId + " failed. Reason: " + eventMap.get("reason");
            } 
            else if (eventMap.containsKey("partnerId") && eventMap.containsKey("assignedAt")) {
                resolvedEventType = "DELIVERY_ASSIGNED";
                message = "Dear Customer, delivery partner #" + eventMap.get("partnerId") + " has been assigned to deliver your order #" + orderId;
            } 
            else if (eventMap.containsKey("pickedUpAt") && !eventMap.containsKey("status")) {
                resolvedEventType = "ORDER_PICKED_UP";
                message = "Dear Customer, your order #" + orderId + " has been picked up by the delivery partner.";
            } 
            else if (eventMap.containsKey("outForDeliveryAt")) {
                resolvedEventType = "OUT_FOR_DELIVERY";
                message = "Dear Customer, your order #" + orderId + " is out for delivery!";
            } 
            else if (eventMap.containsKey("deliveredAt")) {
                resolvedEventType = "ORDER_DELIVERED";
                message = "Dear Customer, your order #" + orderId + " has been delivered successfully. Enjoy your meal!";
            }

            if (message != null) {
                sendAndSave(orderId, customerId, resolvedEventType, message);
            } else {
                log.debug("Unmapped event schema or properties. Skipping notification logic.");
            }

        } catch (Exception e) {
            log.error("Failed to parse and process event payload", e);
        }
    }

    private void sendAndSave(Long orderId, Long customerId, String eventType, String message) {
        NotificationStatus status = NotificationStatus.SENT;
        
        try {
            // Simulate sending notification to console
            log.info("\n==================================================\n" +
                     "[NOTIFICATION SENT]\n" +
                     "Channel: CONSOLE\n" +
                     "Recipient Customer: {}\n" +
                     "Event: {}\n" +
                     "Message: {}\n" +
                     "==================================================", 
                     customerId != null ? customerId : "Unknown", eventType, message);
        } catch (Exception e) {
            log.error("Failed to send notification via console simulator", e);
            status = NotificationStatus.FAILED;
        }

        Notification notification = Notification.builder()
                .orderId(orderId)
                .customerId(customerId)
                .eventType(eventType)
                .channel(NotificationChannel.CONSOLE)
                .message(message)
                .status(status)
                .build();

        notificationRepository.save(notification);
        log.info("Saved notification history for order {}", orderId);
    }

    @Transactional
    public void sendTestNotification(Long orderId, Long customerId, String message) {
        sendAndSave(orderId, customerId, "TEST_NOTIFICATION", message);
    }

    @Transactional(readOnly = true)
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByOrderId(Long orderId) {
        return notificationRepository.findByOrderId(orderId);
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
}
