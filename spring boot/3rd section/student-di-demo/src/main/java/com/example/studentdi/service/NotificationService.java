package com.example.studentdi.service;

// One interface, two implementations -> shows how Spring chooses what to inject
public interface NotificationService {
    String notifyStudent(String email, String message);
}
