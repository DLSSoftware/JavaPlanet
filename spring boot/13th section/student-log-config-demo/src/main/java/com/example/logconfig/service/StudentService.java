package com.example.logconfig.service;

import com.example.logconfig.entity.Student;
import com.example.logconfig.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;
    private final LoggingSystem loggingSystem;   // lets us change levels while the app is running

    @Value("${app.log.dir:logs}")
    private String logDir;

    public StudentService(StudentRepository studentRepository, LoggingSystem loggingSystem) {
        this.studentRepository = studentRepository;
        this.loggingSystem = loggingSystem;
    }

    // ---------------- Student operations ----------------

    public Student create(Student student) {
        log.info("Creating student with email={}", student.getEmail());
        if (studentRepository.existsByEmail(student.getEmail())) {
            log.warn("Create rejected - email already exists: {}", student.getEmail());
            throw new IllegalArgumentException("Email already registered: " + student.getEmail());
        }
        try {
            Student saved = studentRepository.save(student);
            log.info("Student created successfully with id={}", saved.getId());
            log.debug("Saved student details: name={}, course={}", saved.getName(), saved.getCourse());
            return saved;
        } catch (Exception ex) {
            log.error("Failed to create student with email={}", student.getEmail(), ex);
            throw ex;
        }
    }

    public List<Student> getAll() {
        log.info("Fetching all students");
        List<Student> students = studentRepository.findAll();
        log.debug("Total students found: {}", students.size());
        return students;
    }

    public Student getById(Long id) {
        log.info("Fetching student with id={}", id);
        return studentRepository.findById(id).orElseThrow(() -> {
            log.warn("Student not found with id={}", id);
            return new IllegalArgumentException("Student not found: " + id);
        });
    }

    // ---------------- Log configuration helpers (for the experiment) ----------------

    // Writes many lines quickly so the 10KB limit is crossed and the file rolls over
    public int generateLogs(int count) {
        log.info("Generating {} sample log lines", count);
        for (int i = 1; i <= count; i++) {
            log.info("Sample log line {} - Student processing batch in progress", i);
        }
        return count;
    }

    // Writes an ERROR with a stack trace so it appears in student-error.log
    public void simulateError() {
        try {
            Object value = null;
            value.toString();   // deliberate NullPointerException
        } catch (Exception ex) {
            log.error("Simulated failure while processing student batch", ex);
        }
    }

    // Changes the level of one logger at runtime (no restart needed)
    public void changeLevel(String loggerName, String level) {
        LogLevel logLevel = LogLevel.valueOf(level.toUpperCase());
        loggingSystem.setLogLevel(loggerName, logLevel);
        log.warn("Log level of {} changed to {} at runtime", loggerName, logLevel);
    }

    // Reads the last N lines of student-app.log ("app") or student-error.log ("error")
    public List<String> tailLog(String type, int lines) throws IOException {
        String fileName = "error".equalsIgnoreCase(type) ? "student-error.log" : "student-app.log";
        Path path = Paths.get(logDir, fileName);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Log file not found: " + path.toAbsolutePath());
        }
        List<String> all = Files.readAllLines(path, StandardCharsets.UTF_8);
        int from = Math.max(0, all.size() - lines);
        return new ArrayList<>(all.subList(from, all.size()));
    }

    // Lists current files and rolled-over archive files with their sizes
    public List<String> listLogFiles() throws IOException {
        List<String> result = new ArrayList<>();
        Path dir = Paths.get(logDir);
        if (Files.exists(dir)) {
            try (Stream<Path> files = Files.list(dir)) {
                for (Path p : (Iterable<Path>) files.filter(Files::isRegularFile).sorted()::iterator) {
                    result.add(p.getFileName() + "  (" + Files.size(p) + " bytes)");
                }
            }
        }
        Path archive = dir.resolve("archive");
        if (Files.exists(archive)) {
            try (Stream<Path> files = Files.list(archive)) {
                for (Path p : (Iterable<Path>) files.sorted()::iterator) {
                    result.add("archive/" + p.getFileName() + "  (" + Files.size(p) + " bytes)");
                }
            }
        }
        return result;
    }
}
