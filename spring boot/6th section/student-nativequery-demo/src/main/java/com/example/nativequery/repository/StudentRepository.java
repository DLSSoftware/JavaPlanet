package com.example.nativequery.repository;

import com.example.nativequery.entity.Student;
import com.example.nativequery.projection.StudentPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// With nativeQuery = true the text is sent to MySQL AS WRITTEN:
// use TABLE names (students) and COLUMN names (marks), not entity and field names.
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    // ===== TYPE 1: Native query returning entities =====
    @Query(value = "SELECT * FROM students WHERE department = :department AND marks >= :minMarks ORDER BY marks DESC",
           nativeQuery = true)
    List<Student> findTopStudents(@Param("department") String department, @Param("minMarks") int minMarks);

    // MySQL's LIMIT keyword (JPQL has no LIMIT)
    @Query(value = "SELECT * FROM students ORDER BY marks DESC, name LIMIT :limit", nativeQuery = true)
    List<Student> findTopN(@Param("limit") int limit);

    // ===== TYPE 2: Native query with a projection (the performance report) =====
    // CASE gives a grade; RANK() and AVG() ... OVER (...) are window functions (MySQL 8+),
    // which JPQL cannot express. Each "AS name" alias is matched to a getter in StudentPerformance.
    @Query(value = """
            SELECT id, name, department, marks,
                   CASE WHEN marks >= 90 THEN 'A'
                        WHEN marks >= 75 THEN 'B'
                        WHEN marks >= 60 THEN 'C'
                        ELSE 'D' END AS grade,
                   RANK() OVER (PARTITION BY department ORDER BY marks DESC) AS departmentRank,
                   ROUND(marks - AVG(marks) OVER (PARTITION BY department), 1) AS differenceFromAverage
            FROM students
            ORDER BY department, departmentRank
            """, nativeQuery = true)
    List<StudentPerformance> performanceReport();

    // Same report for ONE department
    @Query(value = """
            SELECT id, name, department, marks,
                   CASE WHEN marks >= 90 THEN 'A'
                        WHEN marks >= 75 THEN 'B'
                        WHEN marks >= 60 THEN 'C'
                        ELSE 'D' END AS grade,
                   RANK() OVER (PARTITION BY department ORDER BY marks DESC) AS departmentRank,
                   ROUND(marks - AVG(marks) OVER (PARTITION BY department), 1) AS differenceFromAverage
            FROM students
            WHERE department = :department
            ORDER BY departmentRank
            """, nativeQuery = true)
    List<StudentPerformance> performanceReportByDepartment(@Param("department") String department);

    // ===== TYPE 3: Native query returning a single value =====
    // Percentage of students whose marks are at least :passMarks
    @Query(value = "SELECT ROUND(100.0 * SUM(CASE WHEN marks >= :passMarks THEN 1 ELSE 0 END) / COUNT(*), 1) FROM students",
           nativeQuery = true)
    Double passPercentage(@Param("passMarks") int passMarks);

    // ===== TYPE 4: Native modifying query (UPDATE / DELETE) =====
    // LEAST() is a MySQL function: marks never go above 100
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE students SET marks = LEAST(marks + :bonus, 100) WHERE department = :department",
           nativeQuery = true)
    int addBonus(@Param("department") String department, @Param("bonus") int bonus);
}
