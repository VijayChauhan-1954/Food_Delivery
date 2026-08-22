package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.DeliveryPartner;
import com.Project.Food_Delivery.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    Optional<DeliveryPartner> findByUser(User user);
    List<DeliveryPartner> findByAvailableTrueAndActiveTrue();
}