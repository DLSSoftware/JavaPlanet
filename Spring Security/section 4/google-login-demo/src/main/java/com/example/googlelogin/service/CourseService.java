package com.example.googlelogin.service;

import com.example.googlelogin.entity.Course;
import com.example.googlelogin.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course create(Map<String, String> body, String facultyEmail) {
        String title = body.get("title");
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "missing_field: title");
        }
        Course course = new Course();
        course.setTitle(title.trim());
        course.setDescription(body.get("description"));
        course.setCreatedBy(facultyEmail);
        course.setCreatedAt(LocalDateTime.now());
        return courseRepository.save(course);
    }
}
