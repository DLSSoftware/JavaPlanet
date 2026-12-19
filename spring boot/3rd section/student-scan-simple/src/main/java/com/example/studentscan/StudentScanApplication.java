package com.example.studentscan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Scans com.example.studentscan and all sub-packages (controller, service, repository, config)
@SpringBootApplication
public class StudentScanApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentScanApplication.class, args);
    }
}
