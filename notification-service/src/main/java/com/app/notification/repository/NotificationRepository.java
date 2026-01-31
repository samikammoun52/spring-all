package com.app.notification.repository;

import com.app.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientEmail(String email);

    List<Notification> findByStatus(Notification.NotificationStatus status);

    List<Notification> findByType(Notification.NotificationType type);

    List<Notification> findByUserId(Long userId);

    List<Notification> findByCourseId(Long courseId);

    List<Notification> findByPaymentId(Long paymentId);

    List<Notification> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<Notification> findByStatusOrderByCreatedAtDesc(Notification.NotificationStatus status);

    List<Notification> findAllByOrderByCreatedAtDesc();

    long countByStatus(Notification.NotificationStatus status);
}
