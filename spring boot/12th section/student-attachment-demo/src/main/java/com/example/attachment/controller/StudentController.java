package com.example.attachment.controller;

import com.example.attachment.entity.Student;
import com.example.attachment.service.StudentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Student student) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(studentService.add(student));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public List<Student> getAll() {
        return studentService.getAll();
    }

    // Download the same report in the browser (to preview what will be attached)
    @GetMapping("/report/download")
    public ResponseEntity<byte[]> download() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(studentService.generateReport());
    }

    // Generate the report and email it as an attachment
    @PostMapping("/report/email")
    public ResponseEntity<?> emailReport(@RequestBody Map<String, String> request) {
        String to = request.get("to");
        if (to == null || to.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "'to' email is required"));
        }
        try {
            int count = studentService.sendReport(to);
            return ResponseEntity.ok(Map.of("message", "Report emailed successfully",
                    "to", to, "students", count));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Mail failed: " + ex.getMessage()));
        }
    }
}
