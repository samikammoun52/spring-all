package com.app.notification.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${app.notification.mode:console}")
    private String notificationMode;

    @Value("${app.notification.from:noreply@local.test}")
    private String fromAddress;

    public void sendNotification(String to, String subject, String text) {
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
    }

    public void sendNotificationToMultiple(String[] to, String subject, String text) {
        for (String recipient : to) {
            sendNotification(recipient, subject, text);
        }
    }
}