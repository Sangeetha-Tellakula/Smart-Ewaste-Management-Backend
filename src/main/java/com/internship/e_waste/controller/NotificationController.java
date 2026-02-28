package com.internship.e_waste.controller;

import com.internship.e_waste.service.AuthService;
import com.internship.e_waste.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final AuthService authService;

    /** 🔹 Get all notifications for logged-in user */
    @GetMapping
    public ResponseEntity<?> getNotifications(@RequestHeader("Authorization") String token) {
        Long userId = authService.getUserIdFromToken(token);
        return ResponseEntity.ok(notificationService.getUserNotifications(userId));
    }

    /** 🔹 Get unread count */
    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadCount(@RequestHeader("Authorization") String token) {
        Long userId = authService.getUserIdFromToken(token);
        return ResponseEntity.ok(notificationService.countUnread(userId));
    }

    /** 🔹 Mark all user notifications as read */
    @PostMapping("/mark-read")
    public ResponseEntity<?> markAllAsRead(@RequestHeader("Authorization") String token) {
        Long userId = authService.getUserIdFromToken(token);
        notificationService.getUserNotifications(userId).forEach(n ->
                notificationService.markAsRead(n.getId())
        );
        return ResponseEntity.ok("All notifications marked as read");
    }

    /** 🔹 Mark a single notification as read */
    @PostMapping("/read/{id}")
    public ResponseEntity<?> markOneAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok("Notification marked as read");
    }
}
