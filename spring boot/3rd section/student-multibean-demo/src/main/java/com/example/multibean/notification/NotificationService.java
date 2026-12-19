package com.example.multibean.notification;

// One interface, two beans -> Spring must be told which one to inject
public interface NotificationService {
    String send(String to, String message);
}
