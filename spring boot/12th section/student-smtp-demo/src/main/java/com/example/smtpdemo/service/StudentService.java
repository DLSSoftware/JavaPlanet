package com.example.smtpdemo.service;

import com.example.smtpdemo.entity.Student;
import com.example.smtpdemo.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final JavaMailSender mailSender;   // auto-configured from spring.mail.* properties

    @Value("${app.mail.from}")
    private String fromAddress;

    public StudentService(StudentRepository studentRepository, JavaMailSender mailSender) {
        this.studentRepository = studentRepository;
        this.mailSender = mailSender;
    }

    public Student register(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }

        student.setRegisteredAt(LocalDateTime.now());
        student.setEmailStatus("PENDING");
        Student saved = studentRepository.save(student);

        // Registration succeeds even if the mail server is down
        try {
            sendConfirmation(saved);
            saved.setEmailStatus("SENT");
        } catch (Exception ex) {
            System.err.println("Mail failed: " + ex.getMessage());
            saved.setEmailStatus("FAILED");
        }
        return studentRepository.save(saved);
    }

    public Student resendConfirmation(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
        try {
            sendConfirmation(student);
            student.setEmailStatus("SENT");
        } catch (Exception ex) {
            System.err.println("Mail failed: " + ex.getMessage());
            student.setEmailStatus("FAILED");
        }
        return studentRepository.save(student);
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    private void sendConfirmation(Student student) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(student.getEmail());
        message.setSubject("Registration Confirmation");
        message.setText("Hello " + student.getName() + ",\n\n"
                + "You have been registered successfully for the course: " + student.getCourse() + ".\n"
                + "Your Student ID is " + student.getId() + ".\n\n"
                + "Regards,\nStudent Admissions Team");
        mailSender.send(message);
    }
}
