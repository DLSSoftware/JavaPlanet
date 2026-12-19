package com.example.pagination.controller;

import com.example.pagination.entity.Student;
import com.example.pagination.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    // GET /students?page=0&size=5&sort=name,asc
    @GetMapping
    public Page<Student> getAll(@PageableDefault(size = 5, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return studentService.getAllStudents(pageable);
    }

    // GET /students/department/CSE?page=0&size=3
    @GetMapping("/department/{department}")
    public Page<Student> getByDepartment(@PathVariable String department,
                                         @PageableDefault(size = 5, sort = "name") Pageable pageable) {
        return studentService.getByDepartment(department, pageable);
    }

    // GET /students/search?name=an&page=0&size=3
    @GetMapping("/search")
    public Page<Student> search(@RequestParam String name,
                                @PageableDefault(size = 5, sort = "name") Pageable pageable) {
        return studentService.searchByName(name, pageable);
    }

    // GET /students/slice?age=20&page=0&size=3
    @GetMapping("/slice")
    public Slice<Student> getOlderThan(@RequestParam Integer age,
                                       @PageableDefault(size = 5, sort = "age") Pageable pageable) {
        return studentService.getOlderThan(age, pageable);
    }
}
