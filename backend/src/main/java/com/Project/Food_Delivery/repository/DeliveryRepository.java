package com.Project.Food_Delivery.repository;

import com.Project.Food_Delivery.entity.CustomerOrder;
import com.Project.Food_Delivery.entity.Delivery;
import com.Project.Food_Delivery.entity.DeliveryPartner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrder(CustomerOrder order);
    List<Delivery> findByDeliveryPartnerOrderByAssignedAtDesc(DeliveryPartner partner);
}