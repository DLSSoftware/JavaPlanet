package com.javaplanet.enrollment.controller;

import com.javaplanet.enrollment.entity.Course;
import com.javaplanet.enrollment.entity.Student;
import com.javaplanet.enrollment.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Course create(@RequestBody Course course) {
        return courseService.createCourse(course);
    }

    @GetMapping
    public List<Course> getAll() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    public Course getOne(@PathVariable Long id) {
        return courseService.getCourse(id);
    }

    @GetMapping("/{courseId}/students")
    public List<Student> getStudents(@PathVariable Long courseId) {
        return courseService.getStudentsOfCourse(courseId);
    }
}
