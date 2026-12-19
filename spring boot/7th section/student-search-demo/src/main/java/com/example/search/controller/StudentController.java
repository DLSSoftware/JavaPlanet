package com.example.search.controller;

import com.example.search.entity.Student;
import com.example.search.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // POST /students
    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.save(student));
    }

    // POST /students/bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<Student>> createBulk(@RequestBody List<Student> students) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.saveAll(students));
    }

    // GET /students
    @GetMapping
    public List<Student> getAll() {
        return studentService.getAll();
    }

    // GET /students/search/name?name=an
    @GetMapping("/search/name")
    public List<Student> searchByName(@RequestParam String name) {
        return studentService.searchByName(name);
    }

    // GET /students/search/email?email=gmail
    @GetMapping("/search/email")
    public List<Student> searchByEmail(@RequestParam String email) {
        return studentService.searchByEmail(email);
    }

    // GET /students/search/department?department=CSE
    @GetMapping("/search/department")
    public List<Student> searchByDepartment(@RequestParam String department) {
        return studentService.searchByDepartment(department);
    }

    // GET /students/search/keyword?keyword=cse
    @GetMapping("/search/keyword")
    public List<Student> searchByKeyword(@RequestParam String keyword) {
        return studentService.searchByKeyword(keyword);
    }

    // GET /students/search?name=an&email=mail&department=CSE   (all three optional)
    @GetMapping("/search")
    public List<Student> search(@RequestParam(required = false) String name,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String department) {
        return studentService.searchByFilters(name, email, department);
    }
}
