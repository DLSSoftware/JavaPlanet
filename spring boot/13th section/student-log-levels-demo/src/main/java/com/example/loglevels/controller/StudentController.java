package com.example.loglevels.controller;

import com.example.loglevels.entity.Student;
import com.example.loglevels.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Student student) {
        log.info("POST /students/register called");
        log.debug("Controller DEBUG (hidden, controller level is INFO)");
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(studentService.register(student));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Registration failed"));
        }
    }

    @PutMapping("/{id}/marks")
    public ResponseEntity<?> updateMarks(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        log.info("PUT /students/{}/marks called", id);
        try {
            return ResponseEntity.ok(studentService.updateMarks(id, request.get("marks")));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{id}/process-result")
    public ResponseEntity<?> processResult(@PathVariable Long id) {
        log.info("POST /students/{}/process-result called", id);
        try {
            return ResponseEntity.ok(studentService.processResult(id));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public List<Student> getAll() {
        log.info("GET /students called");
        return studentService.getAll();
    }

    @GetMapping("/log-demo")
    public Map<String, String> logDemo() {
        log.info("GET /students/log-demo called");
        studentService.logAllLevels();
        return Map.of("message", "Check the console: service shows all 5 levels, controller shows INFO and above");
    }
}
