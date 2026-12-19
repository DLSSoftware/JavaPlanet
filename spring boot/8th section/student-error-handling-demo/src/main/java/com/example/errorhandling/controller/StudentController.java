package com.example.errorhandling.controller;

import com.example.errorhandling.entity.Student;
import com.example.errorhandling.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/students")
@Validated   // needed so rules on @RequestParam / @PathVariable are checked too
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // POST /students   (body is validated; failures go to GlobalExceptionHandler)
    @PostMapping
    public ResponseEntity<Student> register(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.register(student));
    }

    // GET /students
    @GetMapping
    public List<Student> getAll() {
        return studentService.getAll();
    }

    // GET /students/by-age?age=22   (request parameter is validated)
    @GetMapping("/by-age")
    public List<Student> getByAge(
            @RequestParam
            @Min(value = 18, message = "Age must be at least 18")
            @Max(value = 60, message = "Age must not be more than 60") Integer age) {
        return studentService.getByAge(age);
    }

    // GET /students/1
    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return studentService.getById(id);
    }
}
