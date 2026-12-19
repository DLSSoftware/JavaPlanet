package com.example.relationship;

import com.example.relationship.entity.Department;
import com.example.relationship.entity.Student;
import com.example.relationship.repository.DepartmentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class RelationshipApplication {

    public static void main(String[] args) {
        SpringApplication.run(RelationshipApplication.class, args);
    }

    // Adds sample data once. Saving a Department also saves its students (cascade).
    @Bean
    CommandLineRunner seedData(DepartmentRepository departmentRepository) {
        return args -> {
            if (departmentRepository.count() == 0) {
                Department cse = new Department("CSE");
                cse.addStudent(new Student("Ravi Kumar", "ravi@example.com"));
                cse.addStudent(new Student("Anil Verma", "anil@example.com"));

                Department ece = new Department("ECE");
                ece.addStudent(new Student("Sneha Reddy", "sneha@example.com"));
                ece.addStudent(new Student("Ravi Teja", "teja@example.com"));

                Department it = new Department("IT");
                it.addStudent(new Student("Priya Nair", "priya@example.com"));

                departmentRepository.saveAll(List.of(cse, ece, it));
            }
        };
    }
}
