package com.example.sorting.controller;

import com.example.sorting.entity.Student;
import com.example.sorting.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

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

    // GET /students/sorted/name  (fixed: name ascending)
    @GetMapping("/sorted/name")
    public List<Student> sortedByName() {
        return studentService.getAllSortedByNameAsc();
    }

    // GET /students/sort?field=age&direction=desc  (single field)
    @GetMapping("/sort")
    public List<Student> sort(@RequestParam(defaultValue = "name") String field,
                              @RequestParam(defaultValue = "asc") String direction) {
        return studentService.getAllSorted(field, direction);
    }

    // GET /students/sort/multiple?orders=department:asc,age:desc  (multiple fields)
    @GetMapping("/sort/multiple")
    public List<Student> sortMultiple(@RequestParam String orders) {
        return studentService.getAllSortedByOrders(orders);
    }

    // GET /students/department/CSE/sort?field=registrationDate&direction=desc
    @GetMapping("/department/{department}/sort")
    public List<Student> byDepartmentSorted(@PathVariable String department,
                                            @RequestParam(defaultValue = "name") String field,
                                            @RequestParam(defaultValue = "asc") String direction) {
        return studentService.getByDepartmentSorted(department, field, direction);
    }

    // GET /students/older?age=19&page=0&size=4&sort=age,desc&sort=name,asc  (sorting + paging)
    @GetMapping("/older")
    public Page<Student> older(@RequestParam Integer age,
                               @PageableDefault(size = 5, sort = "name") Pageable pageable) {
        return studentService.getOlderThan(age, pageable);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
