package com.example.parentchild.repository;

import com.example.parentchild.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    // Walks the relationship: student.department.id = ?
    List<Student> findByDepartmentId(Long departmentId);

    long countByDepartmentId(Long departmentId);
}
