package com.example.multibean.service;

import com.example.multibean.entity.Student;
import com.example.multibean.notification.NotificationService;
import com.example.multibean.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StudentService {

    private final StudentRepository repository;

    // 1) No qualifier -> Spring picks the @Primary bean (Email)
    private final NotificationService defaultNotifier;

    // 2) @Qualifier -> explicitly asks for the SMS bean by name
    private final NotificationService smsNotifier;

    // 3) Map -> Spring injects ALL NotificationService beans (key = bean name)
    private final Map<String, NotificationService> allNotifiers;

    public StudentService(StudentRepository repository,
                          NotificationService defaultNotifier,
                          @Qualifier("smsNotificationService") NotificationService smsNotifier,
                          Map<String, NotificationService> allNotifiers) {
        this.repository = repository;
        this.defaultNotifier = defaultNotifier;
        this.smsNotifier = smsNotifier;
        this.allNotifiers = allNotifiers;
        System.out.println(">>> default (primary): " + defaultNotifier.getClass().getSimpleName());
        System.out.println(">>> qualified (sms)  : " + smsNotifier.getClass().getSimpleName());
        System.out.println(">>> all beans        : " + allNotifiers.keySet());
    }

    // Welcome message always goes through the default (Email) notifier
    public Student save(Student student) {
        Student saved = repository.save(student);
        defaultNotifier.send(saved.getEmail(), "Welcome " + saved.getName() + "!");
        return saved;
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public Student findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Student not found: " + id));
    }

    // Reminder always goes through SMS (qualified bean)
    public String sendReminder(Long id) {
        Student s = findById(id);
        return smsNotifier.send(s.getPhone(), "Class reminder for " + s.getCourse());
    }

    // Channel chosen at runtime: "email" or "sms"
    public String notifyBy(Long id, String type, String message) {
        NotificationService notifier = allNotifiers.get(type + "NotificationService");
        if (notifier == null) {
            throw new IllegalArgumentException("Unknown type '" + type + "'. Use email or sms");
        }
        Student s = findById(id);
        String to = type.equals("sms") ? s.getPhone() : s.getEmail();
        return notifier.send(to, message);
    }
}
