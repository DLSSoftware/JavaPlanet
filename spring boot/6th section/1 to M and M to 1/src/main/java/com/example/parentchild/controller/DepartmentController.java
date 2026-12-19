package com.example.parentchild.controller;

import com.example.parentchild.entity.Department;
import com.example.parentchild.entity.Student;
import com.example.parentchild.service.DepartmentService;
import com.example.parentchild.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final StudentService studentService;

    public DepartmentController(DepartmentService departmentService, StudentService studentService) {
        this.departmentService = departmentService;
        this.studentService = studentService;
    }

    // ---------- PARENT ----------
    // The body may contain a "students" array: they are saved together with the department
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody Department department) {
        return departmentService.create(department)
                .<ResponseEntity<Object>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Department already exists")));
    }

    // Efficient: parents and children in ONE query (JOIN FETCH)
    @GetMapping
    public List<Department> getAll() {
        return departmentService.findAllWithStudents();
    }

    // Same output, but 1 + N queries (compare the console!)
    @GetMapping("/lazy")
    public List<Department> getAllLazy() {
        return departmentService.findAllLazy();
    }

    // Find parents by a property of their children
    @GetMapping("/by-student")
    public List<Department> byStudent(@RequestParam String name) {
        return departmentService.findByStudentName(name);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Department> getById(@PathVariable Long id) {
        return departmentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> rename(@PathVariable Long id, @RequestBody Department department) {
        return departmentService.rename(id, department.getName())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Also deletes all the department's students (cascade)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return departmentService.delete(id) ? ResponseEntity.noContent().build()
                                            : ResponseEntity.notFound().build();
    }

    // ---------- CHILDREN of a parent ----------
    @GetMapping("/{id}/students")
    public ResponseEntity<List<Student>> students(@PathVariable Long id) {
        if (departmentService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentService.findByDepartment(id));
    }

    @GetMapping("/{id}/students/count")
    public ResponseEntity<Map<String, Long>> studentCount(@PathVariable Long id) {
        if (departmentService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("count", studentService.countByDepartment(id)));
    }

    @PostMapping("/{id}/students")
    public ResponseEntity<Object> addStudent(@PathVariable Long id, @RequestBody Student student) {
        if (studentService.emailExists(student.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already exists"));
        }
        return studentService.addToDepartment(id, student)
                .<ResponseEntity<Object>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Removes ONE child from the parent (orphanRemoval deletes the student row)
    @DeleteMapping("/{id}/students/{studentId}")
    public ResponseEntity<Void> removeStudent(@PathVariable Long id, @PathVariable Long studentId) {
        return departmentService.removeStudent(id, studentId) ? ResponseEntity.noContent().build()
                                                              : ResponseEntity.notFound().build();
    }
}
