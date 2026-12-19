package com.example.derived;

import com.example.derived.entity.Student;
import com.example.derived.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class DerivedQueryApplication {

    public static void main(String[] args) {
        SpringApplication.run(DerivedQueryApplication.class, args);
    }

    // Adds sample students once (only when the table is empty) so the searches have data
    @Bean
    CommandLineRunner seedData(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Student("Ravi Kumar",   "ravi@example.com",  "CSE", 21),
                        new Student("Ravi Teja",    "teja@example.com",  "ECE", 22),
                        new Student("Sneha Reddy",  "sneha@example.com", "ECE", 20),
                        new Student("Anil Verma",   "anil@example.com",  "CSE", 23),
                        new Student("Priya Nair",   "priya@example.com", "IT",  19),
                        new Student("Rahul Sharma", "rahul@example.com", "CSE", 24)));
            }
        };
    }
}
