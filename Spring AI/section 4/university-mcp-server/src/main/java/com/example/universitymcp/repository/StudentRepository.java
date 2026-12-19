package com.example.universitymcp.repository;

import com.example.universitymcp.entity.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByDepartmentIgnoreCase(String department);

    boolean existsByEmail(String email);
}
