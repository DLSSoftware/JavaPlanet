package com.javaplanet.compositekey.controller;

import com.javaplanet.compositekey.entity.StudentCourse;
import com.javaplanet.compositekey.service.StudentCourseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final StudentCourseService enrollmentService;

    public EnrollmentController(StudentCourseService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentCourse enroll(@RequestBody StudentCourse request) {
        return enrollmentService.enroll(request);
    }

    @GetMapping
    public List<StudentCourse> getAll() {
        return enrollmentService.getAll();
    }

    @GetMapping("/student/{studentId}")
    public List<StudentCourse> getByStudent(@PathVariable Long studentId) {
        return enrollmentService.getByStudent(studentId);
    }

    @GetMapping("/course/{courseId}")
    public List<StudentCourse> getByCourse(@PathVariable Long courseId) {
        return enrollmentService.getByCourse(courseId);
    }

    @GetMapping("/student/{studentId}/course/{courseId}")
    public StudentCourse getOne(@PathVariable Long studentId, @PathVariable Long courseId) {
        return enrollmentService.getOne(studentId, courseId);
    }

    @PutMapping("/student/{studentId}/course/{courseId}")
    public StudentCourse updateGrade(@PathVariable Long studentId, @PathVariable Long courseId,
                                     @RequestBody StudentCourse request) {
        return enrollmentService.updateGrade(studentId, courseId, request.getGrade());
    }

    @DeleteMapping("/student/{studentId}/course/{courseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long studentId, @PathVariable Long courseId) {
        enrollmentService.delete(studentId, courseId);
    }
}
