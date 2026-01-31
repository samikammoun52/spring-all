package com.app.notification.controller;

import com.app.notification.entity.Notification;
import com.app.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<?> sendNotification(@RequestParam String to, 
                                               @RequestParam String subject, 
                                               @RequestParam String text,
                                               @RequestParam(required = false) Long userId,
                                               @RequestParam(required = false) Long courseId,
                                               @RequestParam(required = false) Long paymentId) {
        try {
            Notification notification = notificationService.sendNotification(to, subject, text, userId, courseId, paymentId);
            return ResponseEntity.ok(notification);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send notification: " + ex.getMessage());
        }
    }

    @PostMapping("/send-multiple")
    public ResponseEntity<?> sendNotificationToMultiple(@RequestParam String[] to, 
                                                         @RequestParam String subject, 
                                                         @RequestParam String text) {
        try {
            notificationService.sendNotificationToMultiple(to, subject, text);
            return ResponseEntity.ok("Notifications sent to " + to.length + " recipients");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send notifications: " + ex.getMessage());
        }
    }

    // ========== List Notifications ==========

    @GetMapping
    public ResponseEntity<List<Notification>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Notification> getNotificationById(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.getNotificationById(id));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<List<Notification>> getNotificationsByEmail(@PathVariable String email) {
        return ResponseEntity.ok(notificationService.getNotificationsByEmail(email));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Notification>> getNotificationsByStatus(@PathVariable String status) {
        Notification.NotificationStatus notificationStatus = 
                Notification.NotificationStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(notificationService.getNotificationsByStatus(notificationStatus));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getNotificationsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getNotificationsByUserId(userId));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Notification>> getNotificationsByCourseId(@PathVariable Long courseId) {
        return ResponseEntity.ok(notificationService.getNotificationsByCourseId(courseId));
    }

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<Notification>> getNotificationsByPaymentId(@PathVariable Long paymentId) {
        return ResponseEntity.ok(notificationService.getNotificationsByPaymentId(paymentId));
    }

    // ========== Stats ==========

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSent", notificationService.countByStatus(Notification.NotificationStatus.SENT));
        stats.put("totalFailed", notificationService.countByStatus(Notification.NotificationStatus.FAILED));
        stats.put("totalPending", notificationService.countByStatus(Notification.NotificationStatus.PENDING));
        return ResponseEntity.ok(stats);
    }

    // ========== Retry ==========

    @PostMapping("/{id}/retry")
    public ResponseEntity<Notification> retryNotification(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.retryNotification(id));
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("OK");
    }
}