package com.javaplanet.enrollment.repository;

import com.javaplanet.enrollment.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // all students enrolled in a given course (navigates Student.courses.id)
    List<Student> findByCoursesId(Long courseId);
}
