package com.javaplanet.enrollment.controller;

import com.javaplanet.enrollment.entity.Course;
import com.javaplanet.enrollment.entity.Student;
import com.javaplanet.enrollment.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody Student student) {
        return studentService.createStudent(student);
    }

    @GetMapping
    public List<Student> getAll() {
        return studentService.getAllStudents();
    }

    @GetMapping("/{id}")
    public Student getOne(@PathVariable Long id) {
        return studentService.getStudent(id);
    }

    @PostMapping("/{studentId}/courses/{courseId}")
    public Student enroll(@PathVariable Long studentId, @PathVariable Long courseId) {
        return studentService.enroll(studentId, courseId);
    }

    @DeleteMapping("/{studentId}/courses/{courseId}")
    public Student unenroll(@PathVariable Long studentId, @PathVariable Long courseId) {
        return studentService.unenroll(studentId, courseId);
    }

    @GetMapping("/{studentId}/courses")
    public List<Course> getCourses(@PathVariable Long studentId) {
        return studentService.getCoursesOfStudent(studentId);
    }
}
