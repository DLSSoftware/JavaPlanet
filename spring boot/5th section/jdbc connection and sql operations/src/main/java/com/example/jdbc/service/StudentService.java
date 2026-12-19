package com.example.jdbc.service;

import com.example.jdbc.model.Student;
import com.example.jdbc.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student create(Student student) {
        return repository.save(student);
    }

    public List<Student> findAll(String department) {
        return (department == null || department.isBlank())
                ? repository.findAll()
                : repository.findByDepartment(department);
    }

    public Student findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> notFound(id));
    }

    public Student update(Long id, Student student) {
        if (repository.update(id, student) == 0) {          // 0 rows changed -> id does not exist
            throw notFound(id);
        }
        return findById(id);
    }

    public void delete(Long id) {
        if (repository.deleteById(id) == 0) {                // 0 rows removed -> id does not exist
            throw notFound(id);
        }
    }

    public long count() {
        return repository.count();
    }

    // Spring turns this exception into a 404 response by itself (no handler class needed)
    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found with id " + id);
    }
}
