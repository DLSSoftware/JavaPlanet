package com.example.studentprofiles.service;

import com.example.studentprofiles.entity.Student;
import com.example.studentprofiles.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final Environment environment;

    @Value("${server.port}")
    private String serverPort;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.jpa.show-sql}")
    private String showSql;

    public StudentService(StudentRepository repository, Environment environment) {
        this.repository = repository;
        this.environment = environment;
    }

    // Shows which profile is active and which settings it loaded
    public Map<String, Object> getEnvironmentInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("activeProfiles", Arrays.asList(environment.getActiveProfiles()));
        info.put("serverPort", serverPort);
        info.put("databaseUrl", datasourceUrl);
        info.put("showSql", showSql);
        return info;
    }

    public Student addStudent(Student student) {
        return repository.save(student);
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }
}
