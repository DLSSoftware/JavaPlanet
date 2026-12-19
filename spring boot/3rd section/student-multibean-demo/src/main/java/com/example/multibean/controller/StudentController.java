package com.example.multibean.controller;

import com.example.multibean.entity.Student;
import com.example.multibean.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public Student create(@RequestBody Student student) {
        return service.save(student);
    }

    @GetMapping
    public List<Student> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return service.findById(id);
    }

    // Always SMS (@Qualifier)
    @PostMapping("/{id}/reminder")
    public String reminder(@PathVariable Long id) {
        return service.sendReminder(id);
    }

    // Choose at runtime: ?type=email or ?type=sms
    @PostMapping("/{id}/notify")
    public ResponseEntity<String> notify(@PathVariable Long id,
                                         @RequestParam String type,
                                         @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.notifyBy(id, type, body.get("message")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
