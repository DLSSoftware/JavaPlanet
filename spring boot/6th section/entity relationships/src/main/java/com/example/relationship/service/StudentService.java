package com.example.relationship.service;

import com.example.relationship.entity.Department;
import com.example.relationship.entity.Student;
import com.example.relationship.repository.DepartmentRepository;
import com.example.relationship.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;

    public StudentService(StudentRepository studentRepository, DepartmentRepository departmentRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
    }

    public boolean emailExists(String email) {
        return studentRepository.existsByEmail(email);
    }

    // Adds a new student to an existing department. Empty result = department not found.
    @Transactional
    public Optional<Student> addToDepartment(Long departmentId, Student student) {
        return departmentRepository.findById(departmentId).map(department -> {
            student.setId(null);
            student.setDepartment(department);          // sets the foreign key department_id
            return studentRepository.save(student);
        });
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Optional<Student> findById(Long id) {
        return studentRepository.findById(id);
    }

    public List<Student> findByDepartment(Long departmentId) {
        return studentRepository.findByDepartmentId(departmentId);
    }

    // Moves a student to another department by changing the foreign key
    @Transactional
    public Optional<Student> moveToDepartment(Long studentId, Long departmentId) {
        Optional<Student> student = studentRepository.findById(studentId);
        Optional<Department> department = departmentRepository.findById(departmentId);
        if (student.isEmpty() || department.isEmpty()) {
            return Optional.empty();
        }
        student.get().setDepartment(department.get());
        return student;                                  // saved automatically when the transaction ends
    }

    public boolean delete(Long id) {
        if (!studentRepository.existsById(id)) {
            return false;
        }
        studentRepository.deleteById(id);
        return true;
    }
}
