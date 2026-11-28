package com.ankit.HealthCare_Backend.Notification;
import java.util.List;
import org.springframework.stereotype.Service;
import com.ankit.HealthCare_Backend.Exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepo notificationRepo;

    //create notificatiion
    public NotificationEntity createNotification(Long receiverId, String message,Long senderId,NotificationType type){
        NotificationEntity notification=new NotificationEntity();
        notification.setReceiverId(receiverId);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setSenderId(senderId);
        notification.setType(type);
        return notificationRepo.save(notification);
    }

    //get My Notifications of current user
    public List<NotificationEntity> getMyNotification(Long receiverId) {
        return notificationRepo.findByReceiverIdOrderByCreatedAtDesc(receiverId);
    }


    //getUnread Count
    public Long getUnreadNotificationCount(Long receiverId) {
        return notificationRepo.countByReceiverIdAndIsReadFalse(receiverId);
    }

    //mark as Read
    @Transactional
    public String markAsRead(Long notificationId, Long receiverId) {
        NotificationEntity notification = notificationRepo.findByIdAndReceiverId(notificationId, receiverId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        notification.setRead(true);
        notificationRepo.save(notification);
        return "Notification Read";
    }

    //mark All as Read
    @Transactional
    public String markAllAsRead(Long receiverId) {
        List<NotificationEntity> notifications = notificationRepo.findByReceiverIdOrderByCreatedAtDesc(receiverId);
        notifications.forEach(n -> n.setRead(true));
        notificationRepo.saveAll(notifications);
        return "All read Success";
    }
}
