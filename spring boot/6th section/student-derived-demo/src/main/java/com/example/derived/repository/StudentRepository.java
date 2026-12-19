package com.example.derived.repository;

import com.example.derived.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// No SQL and no method bodies: Spring Data reads each method NAME and builds the query.
// Pattern:  findBy + PropertyName + Keyword
public interface StudentRepository extends JpaRepository<Student, Long> {

    // 1. Equality         -> WHERE department = ?
    List<Student> findByDepartment(String department);

    Optional<Student> findByEmail(String email);

    // 2. Text matching    -> WHERE name LIKE %?%   and   WHERE name LIKE ?%
    List<Student> findByNameContaining(String name);

    List<Student> findByNameStartingWith(String prefix);

    // 3. Comparison       -> WHERE age > ?   and   WHERE age BETWEEN ? AND ?
    List<Student> findByAgeGreaterThan(int age);

    List<Student> findByAgeBetween(int min, int max);

    // 4. Combining        -> WHERE department = ? AND age > ?
    List<Student> findByDepartmentAndAgeGreaterThan(String department, int age);

    // 5. Sorting/limiting -> ORDER BY name ASC   and   ORDER BY age DESC LIMIT 3
    List<Student> findByDepartmentOrderByNameAsc(String department);

    List<Student> findTop3ByOrderByAgeDesc();

    // 6. Exists / count   -> returns true/false and a number
    boolean existsByEmail(String email);

    long countByDepartment(String department);
}
