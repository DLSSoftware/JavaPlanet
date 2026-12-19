package com.example.googlelogin.repository;

import com.example.googlelogin.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
