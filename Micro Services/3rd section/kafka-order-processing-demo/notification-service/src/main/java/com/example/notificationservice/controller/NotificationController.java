package com.example.notificationservice.controller;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // GET /api/notifications
    @GetMapping
    public List<Notification> getAllNotifications() {
        return notificationService.getAllNotifications();
    }

    // GET /api/notifications/order/{orderId}
    @GetMapping("/order/{orderId}")
    public List<Notification> getNotificationsByOrder(@PathVariable Long orderId) {
        return notificationService.getNotificationsByOrder(orderId);
    }
}
