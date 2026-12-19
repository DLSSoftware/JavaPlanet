package com.example.notificationservice.service;

import com.example.notificationservice.entity.Notification;
import com.example.notificationservice.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public List<Notification> getNotificationsByOrder(Long orderId) {
        return notificationRepository.findByOrderIdOrderByIdAsc(orderId);
    }

    // Handles ORDER_CREATED, STOCK_RESERVED and STOCK_REJECTED events
    public void handleEvent(Map<String, Object> event) {
        String eventId = String.valueOf(event.get("eventId"));

        // Idempotent: the same event never creates two notifications
        if (notificationRepository.existsByEventId(eventId)) {
            log.info("Event {} was already handled, ignored", eventId);
            return;
        }

        String eventType = String.valueOf(event.get("eventType"));
        String name = String.valueOf(event.get("customerName"));
        Object orderId = event.get("orderId");

        String type;
        String message;
        switch (eventType) {
            case "ORDER_CREATED":
                type = "ORDER_RECEIVED";
                message = "Hi " + name + ", we received your order #" + orderId + ". We are checking the stock.";
                break;
            case "STOCK_RESERVED":
                type = "ORDER_CONFIRMED";
                message = "Hi " + name + ", your order #" + orderId + " is confirmed: "
                        + event.get("quantity") + " x " + event.get("productName")
                        + ". Total: " + event.get("totalAmount");
                break;
            case "STOCK_REJECTED":
                type = "ORDER_REJECTED";
                message = "Hi " + name + ", sorry, your order #" + orderId + " could not be completed. "
                        + event.get("reason");
                break;
            default:
                log.warn("Unknown event type {}, ignored", eventType);
                return;
        }

        Notification notification = new Notification();
        notification.setEventId(eventId);
        notification.setOrderId(Long.valueOf(String.valueOf(orderId)));
        notification.setCustomerName(name);
        notification.setCustomerEmail(String.valueOf(event.get("customerEmail")));
        notification.setType(type);
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);

        // A real system would send an e-mail or SMS here
        log.info("Sending EMAIL to {}: {}", notification.getCustomerEmail(), message);
    }
}
