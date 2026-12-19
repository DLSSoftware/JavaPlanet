package com.example.globalexception.service;

import com.example.globalexception.entity.Course;
import com.example.globalexception.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course createCourse(Course course) {
        if (course.getTitle() == null || course.getTitle().isBlank()) {
            throw new InvalidDataException("Course title is required");
        }
        if (course.getDurationInMonths() == null || course.getDurationInMonths() < 1) {
            throw new InvalidDataException("Course duration must be at least 1 month");
        }
        course.setId(null);
        return courseRepository.save(course);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }
}
