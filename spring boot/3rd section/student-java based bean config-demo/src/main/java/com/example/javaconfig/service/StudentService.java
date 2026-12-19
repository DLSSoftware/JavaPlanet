package com.example.javaconfig.service;

import com.example.javaconfig.entity.Student;
import com.example.javaconfig.model.College;
import com.example.javaconfig.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final College college;   // the @Bean from CollegeConfig

    // Constructor injection: Spring passes the College bean defined in CollegeConfig
    public StudentService(StudentRepository repository, College college) {
        this.repository = repository;
        this.college = college;
    }

    public Student save(Student student) {
        return repository.save(student);
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public Student findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Student not found: " + id));
    }

    // Uses the injected College bean
    public String idCard(Long id) {
        Student s = findById(id);
        return s.getName() + " | " + s.getCourse() + " | " + college.getName()
                + ", " + college.getCity() + " (" + college.getCode() + ")";
    }
}
