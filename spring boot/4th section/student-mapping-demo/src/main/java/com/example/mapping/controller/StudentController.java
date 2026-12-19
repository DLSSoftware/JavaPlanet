package com.example.mapping.controller;

import com.example.mapping.entity.Student;
import com.example.mapping.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Class-level mapping: the base URL for every method below
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    // POST /api/students
    // consumes -> only accepts JSON bodies (other Content-Types get 415)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Student> create(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(student));
    }

    // GET /api/students
    @GetMapping
    public List<Student> getAll() {
        return service.findAll();
    }

    // GET /api/students?course=Java
    // params -> chosen ONLY when the "course" query parameter is present
    @GetMapping(params = "course")
    public List<Student> getByCourse(@RequestParam String course) {
        return service.findByCourse(course);
    }

    // GET /api/students/count
    // The long form: @RequestMapping(value, method). Same as @GetMapping("/count").
    // A literal path like /count wins over the pattern /{id}.
    @RequestMapping(value = "/count", method = RequestMethod.GET)
    public long count() {
        return service.count();
    }

    // GET /api/students/1   ({id} is a path variable)
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT /api/students/1
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Student> update(@PathVariable Long id, @RequestBody Student student) {
        return service.update(id, student)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/students/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id) ? ResponseEntity.noContent().build()
                                  : ResponseEntity.notFound().build();
    }
}
