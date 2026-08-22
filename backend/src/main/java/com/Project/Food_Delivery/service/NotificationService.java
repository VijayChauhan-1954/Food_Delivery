package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.NotificationResponse;
import com.Project.Food_Delivery.entity.*;
import com.Project.Food_Delivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public NotificationResponse create(User user, NotificationType type,
                                       String title, String message, Long orderId) {
        Notification notification = Notification.builder()
                .user(user).type(type).title(title).message(message)
                .orderId(orderId).readFlag(false).build();
        return map(notificationRepository.save(notification));
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> myNotifications(String email, int page, int size) {
        User user = findUser(email);
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.min(Math.max(size, 1), 50)
        );
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::map);
    }

    @Transactional(readOnly = true)
    public long unreadCount(String email) {
        return notificationRepository.countByUserAndReadFlagFalse(findUser(email));
    }

    @Transactional
    public void markRead(Long id, String email) {
        User user = findUser(email);
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));

        if (!n.getUser().getId().equals(user.getId()))
            throw new IllegalArgumentException("Notification does not belong to you");

        n.setReadFlag(true);
        notificationRepository.save(n);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private NotificationResponse map(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId()).type(n.getType()).title(n.getTitle())
                .message(n.getMessage()).orderId(n.getOrderId())
                .read(n.getReadFlag()).createdAt(n.getCreatedAt()).build();
    }
}