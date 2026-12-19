package com.example.parentchild.repository;

import com.example.parentchild.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByNameIgnoreCase(String name);

    // Loads every parent AND its children in ONE query (JOIN FETCH)
    @Query("SELECT DISTINCT d FROM Department d LEFT JOIN FETCH d.students ORDER BY d.name")
    List<Department> findAllWithStudents();

    // Finds PARENTS by a property of their CHILDREN: department.students.name
    List<Department> findDistinctByStudentsNameContainingIgnoreCase(String name);
}
