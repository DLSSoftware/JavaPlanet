package com.example.derived.controller;

import com.example.derived.entity.Student;
import com.example.derived.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Object> create(@RequestBody Student student) {
        if (repository.existsByEmail(student.getEmail())) {                 // existsBy
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already exists"));
        }
        student.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(student));
    }

    @GetMapping
    public List<Student> getAll() {
        return repository.findAll();
    }

    // THE EXPERIMENT
    @GetMapping("/department/{department}")
    public List<Student> byDepartment(@PathVariable String department) {
        return repository.findByDepartment(department);                      // findByDepartment
    }

    // THE EXPERIMENT:  /students/search?name=ravi
    @GetMapping("/search")
    public List<Student> search(@RequestParam String name) {
        return repository.findByNameContaining(name);                        // findByNameContaining
    }

    @GetMapping("/email")
    public ResponseEntity<Student> byEmail(@RequestParam String email) {
        return repository.findByEmail(email)                                 // findByEmail
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/starts-with")
    public List<Student> startsWith(@RequestParam String prefix) {
        return repository.findByNameStartingWith(prefix);                    // StartingWith
    }

    @GetMapping("/older-than/{age}")
    public List<Student> olderThan(@PathVariable int age) {
        return repository.findByAgeGreaterThan(age);                         // GreaterThan
    }

    @GetMapping("/age-between")
    public List<Student> ageBetween(@RequestParam int min, @RequestParam int max) {
        return repository.findByAgeBetween(min, max);                        // Between
    }

    @GetMapping("/department/{department}/older-than/{age}")
    public List<Student> departmentAndAge(@PathVariable String department, @PathVariable int age) {
        return repository.findByDepartmentAndAgeGreaterThan(department, age); // And
    }

    @GetMapping("/department/{department}/sorted")
    public List<Student> departmentSorted(@PathVariable String department) {
        return repository.findByDepartmentOrderByNameAsc(department);        // OrderBy
    }

    @GetMapping("/oldest")
    public List<Student> oldestThree() {
        return repository.findTop3ByOrderByAgeDesc();                        // Top3
    }

    @GetMapping("/count/{department}")
    public long count(@PathVariable String department) {
        return repository.countByDepartment(department);                     // countBy
    }
}
