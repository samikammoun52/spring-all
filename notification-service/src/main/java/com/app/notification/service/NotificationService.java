package com.app.notification.service;

import com.app.notification.entity.Notification;
import com.app.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${app.notification.mode:console}")
    private String notificationMode;

    @Value("${app.notification.from:noreply@local.test}")
    private String fromAddress;

    public Notification sendNotification(String to, String subject, String text) {
        return sendNotification(to, subject, text, null, null, null);
    }

    public Notification sendNotification(String to, String subject, String text, 
                                         Long userId, Long courseId, Long paymentId) {
        // Create notification record
        Notification notification = Notification.builder()
                .recipientEmail(to)
                .subject(subject)
                .content(text)
                .type(Notification.NotificationType.EMAIL)
                .status(Notification.NotificationStatus.PENDING)
                .userId(userId)
                .courseId(courseId)
                .paymentId(paymentId)
                .build();

        try {
            if ("email".equals(notificationMode) && mailSender != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromAddress);
                message.setTo(to);
                message.setSubject(subject);
                message.setText(text);
                mailSender.send(message);
                logger.info("Email envoyé à: {}", to);
            } else {
                // Mode console/dev - log l'email au lieu de l'envoyer
                logger.info("=== EMAIL SIMULÉ ===");
                logger.info("À: {}", to);
                logger.info("Sujet: {}", subject);
                logger.info("Message: {}", text);
                logger.info("====================");
            }

            // Mark as sent
            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email à {}: {}", to, e.getMessage());
            notification.setStatus(Notification.NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
        }

        return notificationRepository.save(notification);
    }

    public void sendNotificationToMultiple(String[] to, String subject, String text) {
        for (String recipient : to) {
            sendNotification(recipient, subject, text);
        }
    }

    // ========== Query Methods ==========

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }

    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
    }

    public List<Notification> getNotificationsByEmail(String email) {
        return notificationRepository.findByRecipientEmail(email);
    }

    public List<Notification> getNotificationsByStatus(Notification.NotificationStatus status) {
        return notificationRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    public List<Notification> getNotificationsByCourseId(Long courseId) {
        return notificationRepository.findByCourseId(courseId);
    }

    public List<Notification> getNotificationsByPaymentId(Long paymentId) {
        return notificationRepository.findByPaymentId(paymentId);
    }

    public long countByStatus(Notification.NotificationStatus status) {
        return notificationRepository.countByStatus(status);
    }

    // ========== Retry Failed ==========

    public Notification retryNotification(Long id) {
        Notification notification = getNotificationById(id);
        if (notification.getStatus() == Notification.NotificationStatus.FAILED) {
            return sendNotification(
                    notification.getRecipientEmail(),
                    notification.getSubject(),
                    notification.getContent(),
                    notification.getUserId(),
                    notification.getCourseId(),
                    notification.getPaymentId()
            );
        }
        return notification;
    }
}