package com.example.studentdi.service;

import org.springframework.stereotype.Service;

// Not primary -> injected only when requested with @Qualifier("smsNotificationService")
@Service
public class SmsNotificationService implements NotificationService {

    @Override
    public String notifyStudent(String email, String message) {
        String result = "SMS for " + email + ": " + message;
        System.out.println(">>> " + result);
        return result;
    }
}
