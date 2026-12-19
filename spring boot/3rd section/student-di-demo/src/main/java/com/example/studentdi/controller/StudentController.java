package com.example.studentdi.controller;

import com.example.studentdi.entity.Student;
import com.example.studentdi.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    // final -> the dependency can never be null or changed after construction
    private final StudentService studentService;

    // THE EXPERIMENT: constructor injection.
    // With a single constructor, @Autowired is optional - Spring injects StudentService automatically.
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
        System.out.println(">>> StudentController created, StudentService injected via constructor");
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.create(student));
    }

    @GetMapping
    public List<Student> getAll(@RequestParam(required = false) String course) {
        return (course == null) ? studentService.findAll() : studentService.findByCourse(course);
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return studentService.findById(id);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student student) {
        return studentService.update(id, student);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
