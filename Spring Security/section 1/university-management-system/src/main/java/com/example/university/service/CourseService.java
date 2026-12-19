package com.example.university.service;

import com.example.university.entity.Course;
import com.example.university.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> getAll() {
        return courseRepository.findAll();
    }

    public List<Course> getByFaculty(String facultyUsername) {
        return courseRepository.findByFacultyUsername(facultyUsername);
    }

    public Course create(Course course, String facultyUsername) {
        if (course.getCode() == null || course.getCode().trim().isEmpty()
                || course.getName() == null || course.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("code and name are required");
        }
        if (course.getCredits() == null || course.getCredits() <= 0) {
            throw new IllegalArgumentException("credits must be greater than 0");
        }
        if (courseRepository.existsByCode(course.getCode())) {
            throw new IllegalArgumentException("Course code already exists");
        }
        course.setId(null);
        course.setFacultyUsername(facultyUsername);
        return courseRepository.save(course);
    }
}
