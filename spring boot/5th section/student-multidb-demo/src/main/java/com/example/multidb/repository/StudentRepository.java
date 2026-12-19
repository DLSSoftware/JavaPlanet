package com.example.multidb.repository;

import com.example.multidb.model.Student;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// The SQL here is standard, so the SAME code runs on H2, MySQL and PostgreSQL.
@Repository
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Student> rowMapper = new BeanPropertyRowMapper<>(Student.class);

    public StudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // CREATE: insert, then read the row back by its unique email (works the same on every database)
    public Student save(Student student) {
        jdbcTemplate.update(
                "INSERT INTO students (name, email, department) VALUES (?, ?, ?)",
                student.getName(), student.getEmail(), student.getDepartment());
        return jdbcTemplate.queryForObject(
                "SELECT id, name, email, department FROM students WHERE email = ?",
                rowMapper, student.getEmail());
    }

    // READ
    public List<Student> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, email, department FROM students ORDER BY id", rowMapper);
    }

    public Optional<Student> findById(Long id) {
        List<Student> result = jdbcTemplate.query(
                "SELECT id, name, email, department FROM students WHERE id = ?", rowMapper, id);
        return result.stream().findFirst();
    }

    // UPDATE
    public int update(Long id, Student student) {
        return jdbcTemplate.update(
                "UPDATE students SET name = ?, email = ?, department = ? WHERE id = ?",
                student.getName(), student.getEmail(), student.getDepartment(), id);
    }

    // DELETE
    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM students WHERE id = ?", id);
    }

    // Asks the connected database for its name, so you can see which one is active
    public String databaseName() {
        return jdbcTemplate.execute((ConnectionCallback<String>) connection -> {
            var meta = connection.getMetaData();
            return meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion();
        });
    }
}
