package com.example.sorting.repository;

import com.example.sorting.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Fixed sorting written into the method name
    List<Student> findAllByOrderByNameAsc();

    // Dynamic sorting: Sort passed as a parameter (inherited findAll(Sort) works too)
    List<Student> findByDepartment(String department, Sort sort);

    // Sorting together with pagination: the Sort travels inside Pageable
    Page<Student> findByAgeGreaterThan(Integer age, Pageable pageable);
}
