package com.example.rowmapping.controller;

import com.example.rowmapping.model.Student;
import com.example.rowmapping.service.StudentService;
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

    // Adds a row so you have more data to map
    @PostMapping
    public ResponseEntity<String> create(@RequestBody Student student) {
        service.create(student);
        return ResponseEntity.status(HttpStatus.CREATED).body("Student added");
    }

    // TYPE 1: RowMapper class   (THE EXPERIMENT)
    @GetMapping
    public List<Student> getAll() {
        return service.findAll();
    }

    // TYPE 2: RowMapper lambda
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // TYPE 3: BeanPropertyRowMapper
    @GetMapping("/auto")
    public List<Student> getAllAuto() {
        return service.findAllAuto();
    }

    // TYPE 4: SingleColumnRowMapper
    @GetMapping("/names")
    public List<String> getNames() {
        return service.findAllNames();
    }

    // TYPE 5: ResultSetExtractor
    @GetMapping("/grouped")
    public Map<String, List<Student>> getGrouped() {
        return service.groupByDepartment();
    }
}
