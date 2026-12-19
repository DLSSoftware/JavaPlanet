package com.example.onetoone.repository;

import com.example.onetoone.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    // Walks the relationship: student.profile.city = ?
    List<Student> findByProfileCity(String city);
}
