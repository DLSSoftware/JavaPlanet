package com.example.search.service;

import com.example.search.entity.Student;
import com.example.search.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public List<Student> saveAll(List<Student> students) {
        return studentRepository.saveAll(students);
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    public List<Student> searchByName(String name) {
        return studentRepository.findByNameContainingIgnoreCase(name.trim());
    }

    public List<Student> searchByEmail(String email) {
        return studentRepository.findByEmailContainingIgnoreCase(email.trim());
    }

    public List<Student> searchByDepartment(String department) {
        return studentRepository.findByDepartmentIgnoreCase(department.trim());
    }

    public List<Student> searchByKeyword(String keyword) {
        return studentRepository.searchByKeyword(keyword.trim());
    }

    // Missing filters become empty text, which the query treats as "match anything"
    public List<Student> searchByFilters(String name, String email, String department) {
        return studentRepository.searchByFilters(clean(name), clean(email), clean(department));
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
