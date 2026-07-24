package com.example.deliveryservice.repository;

import com.example.deliveryservice.entity.DeliveryPartner;
import com.example.deliveryservice.entity.PartnerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    List<DeliveryPartner> findByStatus(PartnerStatus status);
    Optional<DeliveryPartner> findFirstByStatus(PartnerStatus status);
}
