package com.example.multibean.notification;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

// @Primary -> the default choice when nothing else is specified
@Primary
@Service
public class EmailNotificationService implements NotificationService {

    @Override
    public String send(String to, String message) {
        String result = "EMAIL sent to " + to + ": " + message;
        System.out.println(">>> " + result);
        return result;
    }
}
