package com.example.multibean.notification;

import org.springframework.stereotype.Service;

// Bean name = "smsNotificationService" (class name, first letter lowercase)
@Service
public class SmsNotificationService implements NotificationService {

    @Override
    public String send(String to, String message) {
        String result = "SMS sent to " + to + ": " + message;
        System.out.println(">>> " + result);
        return result;
    }
}
