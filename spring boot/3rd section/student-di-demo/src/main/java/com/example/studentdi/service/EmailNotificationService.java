package com.example.studentdi.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

// @Primary -> chosen by default whenever a NotificationService is requested
@Primary
@Service
public class EmailNotificationService implements NotificationService {

    @Override
    public String notifyStudent(String email, String message) {
        String result = "EMAIL to " + email + ": " + message;
        System.out.println(">>> " + result);
        return result;
    }
}
