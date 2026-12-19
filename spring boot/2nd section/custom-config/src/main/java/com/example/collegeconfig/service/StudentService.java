package com.example.collegeconfig.service;

import com.example.collegeconfig.config.CollegeProperties;
import com.example.collegeconfig.entity.Student;
import com.example.collegeconfig.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final CollegeProperties college;

    public StudentService(StudentRepository repository, CollegeProperties college) {
        this.repository = repository;
        this.college = college;
    }

    // Returns the custom configuration values as a simple map
    public Map<String, Object> getCollegeInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("collegeName", college.getName());
        info.put("collegeCode", college.getCode());
        info.put("academicYear", college.getAcademicYear());
        info.put("departmentName", college.getDepartment().getName());
        info.put("departmentCode", college.getDepartment().getCode());
        info.put("departmentHead", college.getDepartment().getHead());
        return info;
    }

    // Department and academic year come from configuration, not from the client
    public Student addStudent(Student student) {
        student.setDepartment(college.getDepartment().getName());
        student.setAcademicYear(college.getAcademicYear());
        return repository.save(student);
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }
}
