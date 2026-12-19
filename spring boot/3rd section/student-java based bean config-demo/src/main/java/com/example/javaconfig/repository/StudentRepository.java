package com.example.javaconfig.repository;

import com.example.javaconfig.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
