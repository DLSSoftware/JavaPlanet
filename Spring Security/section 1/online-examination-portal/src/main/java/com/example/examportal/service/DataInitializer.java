package com.example.examportal.service;

import com.example.examportal.entity.AppUser;
import com.example.examportal.entity.Exam;
import com.example.examportal.repository.AppUserRepository;
import com.example.examportal.repository.ExamRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates sample users (ADMIN, TEACHER, STUDENT) and two sample exams
 * the first time the application starts.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final ExamRepository examRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository appUserRepository, ExamRepository examRepository,
                           PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.examRepository = examRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (appUserRepository.count() == 0) {
            appUserRepository.save(createUser("Admin User", "admin", "Admin@123", "admin@exam.com", "ADMIN"));
            appUserRepository.save(createUser("Tina Teacher", "teacher", "Teacher@123", "teacher@exam.com", "TEACHER"));
            appUserRepository.save(createUser("Sam Student", "student", "Student@123", "student@exam.com", "STUDENT"));
        }
        if (examRepository.count() == 0) {
            examRepository.save(createExam("Java Fundamentals Test", "Java", 60, 100));
            examRepository.save(createExam("Spring Boot Basics Test", "Spring Boot", 45, 50));
        }
    }

    private AppUser createUser(String fullName, String username, String rawPassword, String email, String role) {
        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEmail(email);
        user.setRole(role);
        return user;
    }

    private Exam createExam(String title, String subject, int durationMinutes, int totalMarks) {
        Exam exam = new Exam();
        exam.setTitle(title);
        exam.setSubject(subject);
        exam.setDurationMinutes(durationMinutes);
        exam.setTotalMarks(totalMarks);
        exam.setCreatedBy("teacher");
        return exam;
    }
}
