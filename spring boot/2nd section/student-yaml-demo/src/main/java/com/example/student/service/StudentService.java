package com.example.student.service;

import com.example.student.config.AppProperties;
import com.example.student.model.Student;
import com.example.student.repository.StudentRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final AppProperties props;

    public StudentService(StudentRepository repository, AppProperties props) {
        this.repository = repository;
        this.props = props;
    }

    public Student create(Student s) {
        if (repository.count() >= props.getMaxStudents()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Maximum students limit reached: " + props.getMaxStudents());
        }
        if (!props.getAllowedCourses().contains(s.getCourse())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Course not allowed. Allowed: " + props.getAllowedCourses());
        }
        s.setId(null);
        return repository.save(s);
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id));
    }

    public Student update(Long id, Student s) {
        if (!props.getAllowedCourses().contains(s.getCourse())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Course not allowed. Allowed: " + props.getAllowedCourses());
        }
        Student existing = getById(id);
        existing.setName(s.getName());
        existing.setEmail(s.getEmail());
        existing.setCourse(s.getCourse());
        existing.setAge(s.getAge());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}
