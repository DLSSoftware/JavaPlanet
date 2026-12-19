package com.example.nativequery.controller;

import com.example.nativequery.dto.StudentPerformanceDto;
import com.example.nativequery.entity.Student;
import com.example.nativequery.projection.StudentPerformance;
import com.example.nativequery.service.StudentService;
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

    // TYPE 1: native query returning entities
    @GetMapping("/top")
    public List<Student> top(@RequestParam String department, @RequestParam int minMarks) {
        return service.findTopStudents(department, minMarks);
    }

    @GetMapping("/top-n")
    public List<Student> topN(@RequestParam int limit) {
        return service.findTopN(limit);
    }

    // TYPE 2: THE EXPERIMENT - performance report
    @GetMapping("/report/performance")
    public List<StudentPerformance> performance() {
        return service.performanceReport();
    }

    @GetMapping("/report/performance/{department}")
    public List<StudentPerformance> performanceByDepartment(@PathVariable String department) {
        return service.performanceReport(department);
    }

    // Same report using classes (DTO class + class-based repository)
    @GetMapping("/report/performance-class")
    public List<StudentPerformanceDto> performanceWithClasses() {
        return service.performanceReportWithClasses();
    }

    // TYPE 3: single value
    @GetMapping("/report/pass-percentage")
    public Map<String, Double> passPercentage(@RequestParam int passMarks) {
        return Map.of("passPercentage", service.passPercentage(passMarks));
    }

    // TYPE 4: native update
    @PutMapping("/department/{department}/bonus")
    public Map<String, Integer> addBonus(@PathVariable String department, @RequestParam int marks) {
        return Map.of("updatedRows", service.addBonus(department, marks));
    }
}
