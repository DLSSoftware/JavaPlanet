package com.example.repotestdemo.repository;

import com.example.repotestdemo.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Derived queries
    Optional<Student> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Student> findByDepartment(String department);

    List<Student> findByNameContainingIgnoreCase(String keyword);

    // Custom JPQL query
    @Query("SELECT s FROM Student s WHERE s.department = :dept ORDER BY s.name ASC")
    List<Student> findByDepartmentSortedByName(@Param("dept") String department);
}
