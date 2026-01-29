package com.app.notification.controller;

import com.app.notification.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<?> sendNotification(@RequestParam String to, @RequestParam String subject, @RequestParam String text) {
        try {
            notificationService.sendNotification(to, subject, text);
            return ResponseEntity.ok("Notification sent");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send notification: " + ex.getMessage());
        }
    }

    @PostMapping("/send-multiple")
    public ResponseEntity<?> sendNotificationToMultiple(@RequestParam String[] to, @RequestParam String subject, @RequestParam String text) {
        try {
            notificationService.sendNotificationToMultiple(to, subject, text);
            return ResponseEntity.ok("Notifications sent to " + to.length + " recipients");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send notifications: " + ex.getMessage());
        }
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("OK");
    }
}