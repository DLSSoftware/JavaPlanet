package com.example.custom;

import com.example.custom.entity.Student;
import com.example.custom.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CustomQueryApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomQueryApplication.class, args);
    }

    // Adds sample students once (only when the table is empty)
    @Bean
    CommandLineRunner seedData(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Student("Ravi Kumar",   "ravi@example.com",  "CSE", 21, 85),
                        new Student("Ravi Teja",    "teja@example.com",  "ECE", 22, 72),
                        new Student("Sneha Reddy",  "sneha@example.com", "ECE", 20, 91),
                        new Student("Anil Verma",   "anil@example.com",  "CSE", 23, 58),
                        new Student("Priya Nair",   "priya@example.com", "IT",  19, 91),
                        new Student("Rahul Sharma", "rahul@example.com", "CSE", 24, 77)));
            }
        };
    }
}
