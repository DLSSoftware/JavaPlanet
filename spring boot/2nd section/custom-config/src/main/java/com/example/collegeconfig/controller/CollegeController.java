package com.example.collegeconfig.controller;

import com.example.collegeconfig.entity.Student;
import com.example.collegeconfig.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CollegeController {

    private final StudentService service;

    public CollegeController(StudentService service) {
        this.service = service;
    }

    @GetMapping("/college/info")
    public Map<String, Object> getCollegeInfo() {
        return service.getCollegeInfo();
    }

    @PostMapping("/students")
    public ResponseEntity<Student> addStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addStudent(student));
    }

    @GetMapping("/students")
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }
}
