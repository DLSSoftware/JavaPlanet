package com.example.custom.controller;

import com.example.custom.dto.DepartmentReport;
import com.example.custom.entity.Student;
import com.example.custom.repository.StudentRepository;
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
        if (repository.existsByEmail(student.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already exists"));
        }
        student.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(student));
    }

    @GetMapping
    public List<Student> getAll() {
        return repository.findAll();
    }

    // ---------- FILTERING (JPQL) ----------
    @GetMapping("/top-performers")
    public List<Student> topPerformers(@RequestParam String department, @RequestParam int minMarks) {
        return repository.findTopPerformers(department, minMarks);
    }

    @GetMapping("/search")
    public List<Student> search(@RequestParam String keyword) {
        return repository.searchByKeyword(keyword);
    }

    @GetMapping("/age-range")
    public List<Student> ageRange(@RequestParam int min, @RequestParam int max) {
        return repository.findByAgeRange(min, max);
    }

    // ---------- FILTERING (native SQL) ----------
    @GetMapping("/highest")
    public List<Student> highest() {
        return repository.findHighestScorers();
    }

    // ---------- REPORTING ----------
    @GetMapping("/report/departments")
    public List<DepartmentReport> departmentReport() {
        return repository.departmentReport();
    }

    // ---------- MODIFYING ----------
    // PUT /students/department/CSE/bonus?marks=5
    @PutMapping("/department/{department}/bonus")
    public Map<String, Integer> addBonus(@PathVariable String department, @RequestParam int marks) {
        return Map.of("updatedRows", repository.addBonusMarks(department, marks));
    }

    // DELETE /students/below/60
    @DeleteMapping("/below/{marks}")
    public Map<String, Integer> deleteBelow(@PathVariable int marks) {
        return Map.of("deletedRows", repository.deleteBelowMarks(marks));
    }
}
