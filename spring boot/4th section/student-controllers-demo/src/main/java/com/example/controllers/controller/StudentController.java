package com.example.controllers.controller;

import com.example.controllers.entity.Student;
import com.example.controllers.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controller 1: everything about STUDENTS lives under /api/students
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    // POST /api/students  -> body (JSON) becomes a Student; reply 201 Created
    @PostMapping
    public ResponseEntity<Student> register(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(student));
    }

    // GET /api/students  or  GET /api/students?name=ravi   (@RequestParam is optional)
    @GetMapping
    public List<Student> list(@RequestParam(required = false) String name) {
        return service.findAll(name);
    }

    // GET /api/students/1  -> 200 with student, or 404
    @GetMapping("/{id}")
    public ResponseEntity<Student> get(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT /api/students/1
    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@PathVariable Long id, @RequestBody Student student) {
        return service.update(id, student)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/students/1  -> 204 No Content, or 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id) ? ResponseEntity.noContent().build()
                                  : ResponseEntity.notFound().build();
    }
}
