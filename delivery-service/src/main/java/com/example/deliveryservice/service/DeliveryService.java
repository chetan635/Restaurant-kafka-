package com.example.deliveryservice.service;

import com.example.deliveryservice.entity.Delivery;
import com.example.deliveryservice.entity.DeliveryPartner;
import com.example.deliveryservice.entity.DeliveryStatus;
import com.example.deliveryservice.entity.PartnerStatus;
import com.example.deliveryservice.events.*;
import com.example.deliveryservice.exception.DeliveryNotFoundException;
import com.example.deliveryservice.exception.DeliveryPartnerNotFoundException;
import com.example.deliveryservice.kafka.DeliveryEventProducer;
import com.example.deliveryservice.repository.DeliveryPartnerRepository;
import com.example.deliveryservice.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final DeliveryPartnerRepository partnerRepository;
    private final DeliveryEventProducer eventProducer;

    @Transactional
    public void processDelivery(PaymentSucceededEvent event) {
        log.info("Processing delivery assignment for order {}", event.getOrderId());

        // 1. Idempotency Check
        if (deliveryRepository.existsByOrderId(event.getOrderId())) {
            log.warn("Duplicate delivery request for order {}. Skipping.", event.getOrderId());
            return;
        }

        // 2. Find Available Partner
        DeliveryPartner partner = partnerRepository.findFirstByStatus(PartnerStatus.AVAILABLE)
                .orElseThrow(() -> new DeliveryPartnerNotFoundException("No available delivery partners found"));

        // 3. Mark Partner BUSY
        partner.setStatus(PartnerStatus.BUSY);
        partnerRepository.save(partner);
        log.info("Assigned partner {} ({}) to order {}", partner.getName(), partner.getId(), event.getOrderId());

        // 4. Save Delivery
        Delivery delivery = Delivery.builder()
                .orderId(event.getOrderId())
                .customerId(event.getCustomerId())
                .restaurantId(event.getRestaurantId())
                .partner(partner)
                .status(DeliveryStatus.ASSIGNED)
                .assignedAt(Instant.now())
                .build();

        Delivery saved = deliveryRepository.save(delivery);
        log.info("Delivery assigned: ID {}", saved.getId());

        // 5. Publish Assigned Event
        eventProducer.publishDeliveryAssigned(DeliveryAssignedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(saved.getOrderId())
                .partnerId(partner.getId())
                .assignedAt(saved.getAssignedAt())
                .build());
    }

    @Transactional
    public Delivery pickUpOrder(Long orderId) {
        Delivery delivery = getDeliveryByOrderId(orderId);
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new IllegalStateException("Order status must be ASSIGNED to pick it up. Current status: " + delivery.getStatus());
        }

        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpAt(Instant.now());
        Delivery saved = deliveryRepository.save(delivery);
        log.info("Order {} picked up", orderId);

        eventProducer.publishOrderPickedUp(OrderPickedUpEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(saved.getOrderId())
                .pickedUpAt(saved.getPickedUpAt())
                .build());

        return saved;
    }

    @Transactional
    public Delivery outForDelivery(Long orderId) {
        Delivery delivery = getDeliveryByOrderId(orderId);
        if (delivery.getStatus() != DeliveryStatus.PICKED_UP) {
            throw new IllegalStateException("Order status must be PICKED_UP to go out for delivery. Current status: " + delivery.getStatus());
        }

        delivery.setStatus(DeliveryStatus.OUT_FOR_DELIVERY);
        delivery.setOutForDeliveryAt(Instant.now());
        Delivery saved = deliveryRepository.save(delivery);
        log.info("Order {} is out for delivery", orderId);

        eventProducer.publishOutForDelivery(OutForDeliveryEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(saved.getOrderId())
                .outForDeliveryAt(saved.getOutForDeliveryAt())
                .build());

        return saved;
    }

    @Transactional
    public Delivery deliverOrder(Long orderId) {
        Delivery delivery = getDeliveryByOrderId(orderId);
        if (delivery.getStatus() != DeliveryStatus.OUT_FOR_DELIVERY) {
            throw new IllegalStateException("Order status must be OUT_FOR_DELIVERY to mark it delivered. Current status: " + delivery.getStatus());
        }

        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredAt(Instant.now());

        // Mark Partner AVAILABLE again
        DeliveryPartner partner = delivery.getPartner();
        if (partner != null) {
            partner.setStatus(PartnerStatus.AVAILABLE);
            partnerRepository.save(partner);
            log.info("Partner {} is now available again", partner.getName());
        }

        Delivery saved = deliveryRepository.save(delivery);
        log.info("Order {} delivered successfully", orderId);

        eventProducer.publishOrderDelivered(OrderDeliveredEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(saved.getOrderId())
                .deliveredAt(saved.getDeliveredAt())
                .build());

        return saved;
    }

    // Partner APIs
    @Transactional
    public DeliveryPartner createPartner(DeliveryPartner partner) {
        if (partner.getStatus() == null) {
            partner.setStatus(PartnerStatus.AVAILABLE);
        }
        return partnerRepository.save(partner);
    }

    @Transactional(readOnly = true)
    public List<DeliveryPartner> getAllPartners() {
        return partnerRepository.findAll();
    }

    @Transactional
    public DeliveryPartner updatePartnerStatus(Long id, PartnerStatus status) {
        DeliveryPartner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new DeliveryPartnerNotFoundException("Delivery partner not found with id: " + id));
        partner.setStatus(status);
        return partnerRepository.save(partner);
    }

    // Delivery APIs
    @Transactional(readOnly = true)
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Delivery getDeliveryByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery record not found for order: " + orderId));
    }
}
