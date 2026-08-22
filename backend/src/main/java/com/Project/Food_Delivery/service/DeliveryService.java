package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.DeliveryPartnerRequest;
import com.Project.Food_Delivery.dto.DeliveryPartnerResponse;
import com.Project.Food_Delivery.dto.DeliveryResponse;
import com.Project.Food_Delivery.entity.*;
import com.Project.Food_Delivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryPartnerRepository partnerRepository;
    private final DeliveryRepository deliveryRepository;
    private final CustomerOrderRepository orderRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public DeliveryPartnerResponse createPartner(
            DeliveryPartnerRequest request,
            String adminEmail) {

        User admin = findUser(adminEmail);

        DeliveryPartner existing = userRepository.findByEmail(request.getEmail().toLowerCase())
                .map(partnerRepository::findByUser)
                .orElse(java.util.Optional.empty())
                .orElse(null);

        if (existing != null)
            throw new IllegalArgumentException("Delivery partner already exists");

        User partnerUser = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Delivery partner user must already exist"
                ));

        DeliveryPartner partner = DeliveryPartner.builder()
                .user(partnerUser)
                .phone(request.getPhone().trim())
                .vehicleType(request.getVehicleType())
                .vehicleNumber(request.getVehicleNumber())
                .available(true)
                .active(true)
                .build();

        return mapPartner(partnerRepository.save(partner));
    }

    @Transactional(readOnly = true)
    public List<DeliveryPartnerResponse> availablePartners() {
        return partnerRepository.findByAvailableTrueAndActiveTrue()
                .stream()
                .map(this::mapPartner)
                .toList();
    }

    @Transactional
    public DeliveryResponse assign(
            Long orderId,
            Long partnerId,
            String adminEmail) {

        findUser(adminEmail);

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP)
            throw new IllegalArgumentException(
                    "Order must be READY_FOR_PICKUP before delivery assignment"
            );

        DeliveryPartner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery partner not found"));

        if (!Boolean.TRUE.equals(partner.getActive()))
            throw new IllegalArgumentException("Delivery partner is inactive");

        if (!Boolean.TRUE.equals(partner.getAvailable()))
            throw new IllegalArgumentException("Delivery partner is not available");

        Delivery delivery = deliveryRepository.findByOrder(order)
                .orElseGet(() -> Delivery.builder()
                        .order(order)
                        .build());

        delivery.setDeliveryPartner(partner);
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedAt(LocalDateTime.now());

        partner.setAvailable(false);
        partnerRepository.save(partner);

        return mapDelivery(deliveryRepository.save(delivery));
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> myDeliveries(String email) {
        User user = findUser(email);

        DeliveryPartner partner = partnerRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Delivery partner not found"));

        return deliveryRepository.findByDeliveryPartnerOrderByAssignedAtDesc(partner)
                .stream()
                .map(this::mapDelivery)
                .toList();
    }

    @Transactional
    public DeliveryResponse updateDeliveryStatus(
            Long deliveryId,
            DeliveryStatus nextStatus,
            String email) {

        User user = findUser(email);

        DeliveryPartner partner = partnerRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Delivery partner not found"));

        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException("Delivery not found"));

        if (delivery.getDeliveryPartner() == null ||
                !delivery.getDeliveryPartner().getId().equals(partner.getId())) {
            throw new IllegalArgumentException("This delivery is not assigned to you");
        }

        validateTransition(delivery.getStatus(), nextStatus);

        delivery.setStatus(nextStatus);
        CustomerOrder order = delivery.getOrder();

        if (nextStatus == DeliveryStatus.PICKED_UP) {
            delivery.setPickedUpAt(LocalDateTime.now());
        }

        if (nextStatus == DeliveryStatus.OUT_FOR_DELIVERY) {
            delivery.setOutForDeliveryAt(LocalDateTime.now());
            order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
            notificationService.create(order.getUser(), NotificationType.DELIVERY_UPDATE,
                    "Order out for delivery", "Your order " + order.getOrderNumber() + " is on the way.", order.getId());
        }

        if (nextStatus == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(LocalDateTime.now());
            order.setStatus(OrderStatus.DELIVERED);
            order.setDeliveredAt(LocalDateTime.now());
            notificationService.create(order.getUser(), NotificationType.DELIVERY_UPDATE,
                    "Order delivered", "Your order " + order.getOrderNumber() + " has been delivered.", order.getId());
            partner.setAvailable(true);
            partnerRepository.save(partner);
        }

        if (nextStatus == DeliveryStatus.FAILED) {
            partner.setAvailable(true);
            partnerRepository.save(partner);
        }

        orderRepository.save(order);
        return mapDelivery(deliveryRepository.save(delivery));
    }

    private void validateTransition(DeliveryStatus current, DeliveryStatus next) {
        boolean valid =
                (current == DeliveryStatus.ASSIGNED && next == DeliveryStatus.PICKED_UP) ||
                (current == DeliveryStatus.PICKED_UP && next == DeliveryStatus.OUT_FOR_DELIVERY) ||
                (current == DeliveryStatus.OUT_FOR_DELIVERY &&
                        (next == DeliveryStatus.DELIVERED || next == DeliveryStatus.FAILED));

        if (!valid)
            throw new IllegalArgumentException(
                    "Invalid delivery transition: " + current + " -> " + next
            );
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private DeliveryPartnerResponse mapPartner(DeliveryPartner p) {
        return DeliveryPartnerResponse.builder()
                .id(p.getId())
                .userId(p.getUser().getId())
                .email(p.getUser().getEmail())
                .phone(p.getPhone())
                .vehicleType(p.getVehicleType())
                .vehicleNumber(p.getVehicleNumber())
                .available(p.getAvailable())
                .active(p.getActive())
                .build();
    }

    private DeliveryResponse mapDelivery(Delivery d) {
        return DeliveryResponse.builder()
                .id(d.getId())
                .orderId(d.getOrder().getId())
                .orderNumber(d.getOrder().getOrderNumber())
                .deliveryPartnerId(d.getDeliveryPartner() == null
                        ? null : d.getDeliveryPartner().getId())
                .deliveryPartnerEmail(d.getDeliveryPartner() == null
                        ? null : d.getDeliveryPartner().getUser().getEmail())
                .status(d.getStatus())
                .assignedAt(d.getAssignedAt())
                .pickedUpAt(d.getPickedUpAt())
                .outForDeliveryAt(d.getOutForDeliveryAt())
                .deliveredAt(d.getDeliveredAt())
                .deliveryNote(d.getDeliveryNote())
                .build();
    }
}