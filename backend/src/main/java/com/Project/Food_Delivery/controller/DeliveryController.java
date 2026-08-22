package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.DeliveryPartnerRequest;
import com.Project.Food_Delivery.dto.DeliveryPartnerResponse;
import com.Project.Food_Delivery.dto.DeliveryResponse;
import com.Project.Food_Delivery.entity.DeliveryStatus;
import com.Project.Food_Delivery.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping("/partners")
    public ResponseEntity<DeliveryPartnerResponse> createPartner(
            @Valid @RequestBody DeliveryPartnerRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                deliveryService.createPartner(
                        request,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/partners/available")
    public ResponseEntity<List<DeliveryPartnerResponse>> availablePartners() {
        return ResponseEntity.ok(deliveryService.availablePartners());
    }

    @PostMapping("/orders/{orderId}/assign/{partnerId}")
    public ResponseEntity<DeliveryResponse> assign(
            @PathVariable("orderId") Long orderId,
            @PathVariable("partnerId") Long partnerId,
            Authentication authentication) {

        return ResponseEntity.ok(
                deliveryService.assign(
                        orderId,
                        partnerId,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<DeliveryResponse>> myDeliveries(
            Authentication authentication) {

        return ResponseEntity.ok(
                deliveryService.myDeliveries(authentication.getName())
        );
    }

    @PatchMapping("/{deliveryId}/status")
    public ResponseEntity<DeliveryResponse> updateStatus(
            @PathVariable("deliveryId") Long deliveryId,
            @RequestParam("status") DeliveryStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                deliveryService.updateDeliveryStatus(
                        deliveryId,
                        status,
                        authentication.getName()
                )
        );
    }
}