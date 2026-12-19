package com.example.nativequery;

import com.example.nativequery.entity.Student;
import com.example.nativequery.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class NativeQueryApplication {

    public static void main(String[] args) {
        SpringApplication.run(NativeQueryApplication.class, args);
    }

    // Adds sample students once (only when the table is empty)
    @Bean
    CommandLineRunner seedData(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Student("Ravi Kumar",   "ravi@example.com",  "CSE", 85),
                        new Student("Ravi Teja",    "teja@example.com",  "ECE", 72),
                        new Student("Sneha Reddy",  "sneha@example.com", "ECE", 91),
                        new Student("Anil Verma",   "anil@example.com",  "CSE", 58),
                        new Student("Priya Nair",   "priya@example.com", "IT",  91),
                        new Student("Rahul Sharma", "rahul@example.com", "CSE", 77)));
            }
        };
    }
}
