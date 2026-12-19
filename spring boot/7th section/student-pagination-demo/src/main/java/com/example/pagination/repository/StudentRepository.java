package com.example.pagination.repository;

import com.example.pagination.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Page: includes total elements and total pages (runs an extra COUNT query)
    Page<Student> findByDepartment(String department, Pageable pageable);

    Page<Student> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Slice: only knows if a next slice exists (no COUNT query, faster)
    Slice<Student> findByAgeGreaterThan(Integer age, Pageable pageable);
}
