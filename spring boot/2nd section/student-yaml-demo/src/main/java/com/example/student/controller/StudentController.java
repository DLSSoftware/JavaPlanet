package com.example.student.controller;

import com.example.student.config.AppProperties;
import com.example.student.model.Student;
import com.example.student.service.StudentService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentController {

    private final StudentService service;
    private final AppProperties props;

    // @Value reads a single YAML value
    @Value("${spring.application.name}")
    private String serviceName;

    public StudentController(StudentService service, AppProperties props) {
        this.service = service;
        this.props = props;
    }

    @GetMapping("/config")
    public AppProperties config() {
        return props;
    }

    @GetMapping("/service-name")
    public String serviceName() {
        return serviceName;
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody Student s) {
        return service.create(s);
    }

    @GetMapping("/students")
    public List<Student> all() {
        return service.getAll();
    }

    @GetMapping("/students/{id}")
    public Student one(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/students/{id}")
    public Student update(@PathVariable Long id, @RequestBody Student s) {
        return service.update(id, s);
    }

    @DeleteMapping("/students/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
