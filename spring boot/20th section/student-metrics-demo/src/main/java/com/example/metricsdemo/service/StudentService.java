package com.example.metricsdemo.service;

import com.example.metricsdemo.entity.Student;
import com.example.metricsdemo.repository.StudentRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final MeterRegistry meterRegistry;

    // Custom application metrics
    private final Counter studentCreatedCounter;
    private final Counter studentDeletedCounter;
    private final Timer fetchAllTimer;

    public StudentService(StudentRepository studentRepository, MeterRegistry meterRegistry) {
        this.studentRepository = studentRepository;
        this.meterRegistry = meterRegistry;

        // Counter: a value that only goes up
        this.studentCreatedCounter = Counter.builder("student.created")
                .description("Number of students created since the application started")
                .register(meterRegistry);
        this.studentDeletedCounter = Counter.builder("student.deleted")
                .description("Number of students deleted since the application started")
                .register(meterRegistry);

        // Timer: how many times an operation ran and how long it took
        this.fetchAllTimer = Timer.builder("student.fetch.all")
                .description("Time taken to fetch all students")
                .register(meterRegistry);

        // Gauge: a value that can go up and down - read from the database each time it is requested
        Gauge.builder("student.count", studentRepository, StudentRepository::count)
                .description("Current number of students in the database")
                .register(meterRegistry);
    }

    public Student addStudent(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email already registered: " + student.getEmail());
        }
        Student saved = studentRepository.save(student);
        studentCreatedCounter.increment();
        return saved;
    }

    public List<Student> getAllStudents() {
        Timer.Sample sample = Timer.start(meterRegistry);
        List<Student> students = studentRepository.findAll();
        sample.stop(fetchAllTimer);
        return students;
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Student not found with id: " + id));
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
        studentDeletedCounter.increment();
    }
}
