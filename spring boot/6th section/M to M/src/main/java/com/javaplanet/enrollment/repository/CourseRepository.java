package com.javaplanet.enrollment.repository;

import com.javaplanet.enrollment.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // all courses taken by a given student (navigates Course.students.id)
    List<Course> findByStudentsId(Long studentId);
}
