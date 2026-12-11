package com.healthcare.notification.service;

import com.healthcare.notification.entity.NotificationEntity;
import com.healthcare.notification.entity.NotificationType;
import com.healthcare.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationQueryService {

    private final NotificationRepository notificationRepository;
    private final SseNotificationService sseNotificationService;

    public List<NotificationEntity> getMyNotifications(Long userId) {
        return notificationRepository.findByReceiverIdOrderByCreatedAtDesc(userId);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByReceiverIdAndIsReadFalse(userId);
    }

    @Transactional
    public NotificationEntity createAndPush(Long receiverId, String message, Long senderId, NotificationType type) {
        NotificationEntity entity = NotificationEntity.builder()
                .receiverId(receiverId)
                .senderId(senderId)
                .message(message)
                .type(type)
                .isRead(false)
                .build();
        NotificationEntity saved = notificationRepository.save(entity);
        long unreadCount = notificationRepository.countByReceiverIdAndIsReadFalse(receiverId);
        sseNotificationService.pushToUser(receiverId, saved, unreadCount);
        return saved;
    }

    @Transactional
    public String markAsRead(Long notificationId, Long userId) {
        NotificationEntity entity = notificationRepository.findByIdAndReceiverId(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        entity.setRead(true);
        notificationRepository.save(entity);
        return "Notification marked as read";
    }

    @Transactional
    public String markAllAsRead(Long userId) {
        List<NotificationEntity> notifications = notificationRepository.findByReceiverIdOrderByCreatedAtDesc(userId);
        notifications.stream()
                .filter(n -> !n.isRead())
                .forEach(n -> n.setRead(true));
        notificationRepository.saveAll(notifications);
        return "All notifications marked as read";
    }
}
