package com.example.custom.repository;

import com.example.custom.dto.DepartmentReport;
import com.example.custom.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);          // a derived method still works alongside @Query

    // ===== TYPE 1: JPQL query =====
    // Written with the ENTITY name (Student) and FIELD names (department, marks), not table/column names.
    // :department and :minMarks are named parameters.
    @Query("SELECT s FROM Student s WHERE s.department = :department AND s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopPerformers(@Param("department") String department, @Param("minMarks") int minMarks);

    // JPQL with functions and OR: search in name or email, ignoring upper/lower case
    @Query("SELECT s FROM Student s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Student> searchByKeyword(@Param("keyword") String keyword);

    // JPQL with positional parameters: ?1 is the first argument, ?2 the second (no @Param needed)
    @Query("SELECT s FROM Student s WHERE s.age BETWEEN ?1 AND ?2 ORDER BY s.age")
    List<Student> findByAgeRange(int minAge, int maxAge);

    // ===== TYPE 2: Native SQL query =====
    // Real SQL using the TABLE name (students) and COLUMN names. Runs exactly as written on MySQL.
    @Query(value = "SELECT * FROM students WHERE marks = (SELECT MAX(marks) FROM students)", nativeQuery = true)
    List<Student> findHighestScorers();

    // ===== TYPE 3: Reporting query (aggregate + custom result shape) =====
    // "SELECT new ..." builds a DepartmentReport object for each group instead of a Student.
    @Query("SELECT new com.example.custom.dto.DepartmentReport(s.department, COUNT(s), AVG(s.marks), MAX(s.marks)) " +
           "FROM Student s GROUP BY s.department ORDER BY s.department")
    List<DepartmentReport> departmentReport();

    // ===== TYPE 4: Modifying query (UPDATE / DELETE) =====
    // @Modifying is required for UPDATE and DELETE. The return value is the number of rows changed.
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Student s SET s.marks = s.marks + :bonus WHERE s.department = :department AND s.marks + :bonus <= 100")
    int addBonusMarks(@Param("department") String department, @Param("bonus") int bonus);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("DELETE FROM Student s WHERE s.marks < :minMarks")
    int deleteBelowMarks(@Param("minMarks") int minMarks);
}
