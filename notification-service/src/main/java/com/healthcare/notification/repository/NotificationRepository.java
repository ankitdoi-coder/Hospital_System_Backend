package com.healthcare.notification.repository;

import com.healthcare.notification.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    List<NotificationEntity> findByReceiverIdOrderByCreatedAtDesc(Long receiverId);
    Optional<NotificationEntity> findByIdAndReceiverId(Long id, Long receiverId);
    long countByReceiverIdAndIsReadFalse(Long receiverId);
}
