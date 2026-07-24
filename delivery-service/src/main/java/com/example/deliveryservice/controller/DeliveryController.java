package com.example.deliveryservice.controller;

import com.example.deliveryservice.entity.Delivery;
import com.example.deliveryservice.entity.DeliveryPartner;
import com.example.deliveryservice.entity.PartnerStatus;
import com.example.deliveryservice.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    // Delivery Partners Admin APIs
    @PostMapping("/partners")
    public ResponseEntity<DeliveryPartner> createPartner(@Valid @RequestBody DeliveryPartner partner) {
        DeliveryPartner created = deliveryService.createPartner(partner);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/partners")
    public ResponseEntity<List<DeliveryPartner>> getAllPartners() {
        List<DeliveryPartner> partners = deliveryService.getAllPartners();
        return ResponseEntity.ok(partners);
    }

    @PatchMapping("/partners/{id}/status")
    public ResponseEntity<DeliveryPartner> updatePartnerStatus(
            @PathVariable Long id,
            @RequestParam PartnerStatus status) {
        DeliveryPartner updated = deliveryService.updatePartnerStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    // Deliveries APIs
    @GetMapping("/deliveries")
    public ResponseEntity<List<Delivery>> getAllDeliveries() {
        List<Delivery> deliveries = deliveryService.getAllDeliveries();
        return ResponseEntity.ok(deliveries);
    }

    @GetMapping("/deliveries/{orderId}")
    public ResponseEntity<Delivery> getDeliveryByOrderId(@PathVariable Long orderId) {
        Delivery delivery = deliveryService.getDeliveryByOrderId(orderId);
        return ResponseEntity.ok(delivery);
    }

    // Manual lifecycle simulation APIs
    @PostMapping("/deliveries/{orderId}/pickup")
    public ResponseEntity<Delivery> pickUpOrder(@PathVariable Long orderId) {
        Delivery updated = deliveryService.pickUpOrder(orderId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/deliveries/{orderId}/out-for-delivery")
    public ResponseEntity<Delivery> outForDelivery(@PathVariable Long orderId) {
        Delivery updated = deliveryService.outForDelivery(orderId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/deliveries/{orderId}/deliver")
    public ResponseEntity<Delivery> deliverOrder(@PathVariable Long orderId) {
        Delivery updated = deliveryService.deliverOrder(orderId);
        return ResponseEntity.ok(updated);
    }
}
