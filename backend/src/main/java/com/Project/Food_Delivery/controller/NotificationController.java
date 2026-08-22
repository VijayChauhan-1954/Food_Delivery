package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.NotificationResponse;
import com.Project.Food_Delivery.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public Page<NotificationResponse> mine(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return notificationService.myNotifications(
                authentication.getName(), page, size
        );
    }

    @GetMapping("/unread-count")
    public long unreadCount(Authentication authentication) {
        return notificationService.unreadCount(authentication.getName());
    }

    @PatchMapping("/{id}/read")
    public void markRead(
            @PathVariable("id") Long id,
            Authentication authentication) {
        notificationService.markRead(id, authentication.getName());
    }
}