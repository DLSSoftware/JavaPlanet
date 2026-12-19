package com.example.healthdemo.service;

import com.example.healthdemo.repository.StudentRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

// Custom health check: can the application actually read the students table?
@Component
public class StudentHealthIndicator implements HealthIndicator {

    private final StudentRepository studentRepository;

    public StudentHealthIndicator(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public Health health() {
        try {
            long totalStudents = studentRepository.count();
            return Health.up()
                    .withDetail("message", "Students table is accessible")
                    .withDetail("totalStudents", totalStudents)
                    .build();
        } catch (Exception ex) {
            return Health.down()
                    .withDetail("message", "Cannot read the students table")
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
