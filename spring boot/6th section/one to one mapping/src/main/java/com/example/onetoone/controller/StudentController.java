package com.example.onetoone.controller;

import com.example.onetoone.entity.Student;
import com.example.onetoone.entity.StudentProfile;
import com.example.onetoone.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Object> create(@RequestBody Student student) {
        return service.create(student)
                .<ResponseEntity<Object>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Email already exists")));
    }

    @GetMapping
    public List<Student> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Students whose profile is in the given city
    @GetMapping("/city/{city}")
    public List<Student> getByCity(@PathVariable String city) {
        return service.findByCity(city);
    }

    // ----- the profile of one student -----
    @GetMapping("/{id}/profile")
    public ResponseEntity<StudentProfile> getProfile(@PathVariable Long id) {
        return service.findById(id)
                .map(Student::getProfile)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create or replace the profile
    @PutMapping("/{id}/profile")
    public ResponseEntity<Student> saveProfile(@PathVariable Long id, @RequestBody StudentProfile profile) {
        return service.saveProfile(id, profile)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/profile")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        return service.removeProfile(id) ? ResponseEntity.noContent().build()
                                         : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id) ? ResponseEntity.noContent().build()
                                  : ResponseEntity.notFound().build();
    }
}
