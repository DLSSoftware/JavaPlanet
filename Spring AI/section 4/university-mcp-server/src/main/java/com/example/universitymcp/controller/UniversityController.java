package com.example.universitymcp.controller;

import com.example.universitymcp.entity.Course;
import com.example.universitymcp.entity.Enrollment;
import com.example.universitymcp.entity.Student;
import com.example.universitymcp.service.UniversityService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints call the same service methods that are exposed as MCP tools.
 * The MCP endpoint itself (/mcp) is created automatically by Spring AI.
 */
@RestController
@RequestMapping("/api/university")
public class UniversityController {

    private final UniversityService service;

    public UniversityController(UniversityService service) {
        this.service = service;
    }

    @PostMapping("/students")
    public ResponseEntity<Student> addStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addStudent(student));
    }

    @GetMapping("/students")
    public List<Student> searchStudents(@RequestParam(required = false) String department) {
        return service.searchStudents(department);
    }

    @GetMapping("/students/{studentId}")
    public Student getStudent(@PathVariable Long studentId) {
        return service.getStudent(studentId);
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> addCourse(@RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addCourse(course));
    }

    @GetMapping("/courses")
    public List<Course> listCourses(@RequestParam(required = false) String department) {
        return service.listCourses(department);
    }

    @PostMapping("/enrollments")
    public ResponseEntity<Enrollment> enroll(@RequestBody Map<String, Object> body) {
        Long studentId = Long.valueOf(String.valueOf(body.get("studentId")));
        String courseCode = String.valueOf(body.get("courseCode"));
        return ResponseEntity.status(HttpStatus.CREATED).body(service.enrollStudent(studentId, courseCode));
    }

    @GetMapping("/students/{studentId}/enrollments")
    public List<Map<String, Object>> enrollments(@PathVariable Long studentId) {
        return service.getStudentEnrollments(studentId);
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return service.getUniversitySummary();
    }
}
