package com.healthcare.notification.controller;

import com.healthcare.notification.entity.NotificationEntity;
import com.healthcare.notification.service.NotificationQueryService;
import com.healthcare.notification.service.SseNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationQueryService notificationQueryService;
    private final SseNotificationService sseNotificationService;

    @GetMapping("/my")
    public ResponseEntity<List<NotificationEntity>> getMyNotifications(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(notificationQueryService.getMyNotifications(userId));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(notificationQueryService.getUnreadCount(userId));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNotifications(
            @RequestHeader("X-User-Id") Long userId) {
        long unreadCount = notificationQueryService.getUnreadCount(userId);
        return sseNotificationService.subscribe(userId, unreadCount);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<String> markRead(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable("id") Long notificationId) {
        return ResponseEntity.ok(notificationQueryService.markAsRead(notificationId, userId));
    }

    @PutMapping("/mark-all-read")
    public ResponseEntity<String> markAllRead(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(notificationQueryService.markAllAsRead(userId));
    }
}
