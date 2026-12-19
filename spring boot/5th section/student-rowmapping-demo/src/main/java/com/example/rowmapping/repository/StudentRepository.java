package com.example.rowmapping.repository;

import com.example.rowmapping.mapper.StudentRowMapper;
import com.example.rowmapping.model.Student;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    public StudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Used only to add data for the experiment
    public int save(Student student) {
        return jdbcTemplate.update(
                "INSERT INTO student_records (full_name, email, department) VALUES (?, ?, ?)",
                student.getFullName(), student.getEmail(), student.getDepartment());
    }

    // ---------- TYPE 1: RowMapper class ----------
    public List<Student> findAll() {
        return jdbcTemplate.query(
                "SELECT id, full_name, email, department FROM student_records ORDER BY id",
                new StudentRowMapper());
    }

    // ---------- TYPE 2: RowMapper as a lambda (inline) ----------
    public Optional<Student> findById(Long id) {
        RowMapper<Student> inlineMapper = (rs, rowNum) -> {
            Student s = new Student();
            s.setId(rs.getLong("id"));
            s.setFullName(rs.getString("full_name"));
            s.setEmail(rs.getString("email"));
            s.setDepartment(rs.getString("department"));
            return s;
        };
        List<Student> result = jdbcTemplate.query(
                "SELECT id, full_name, email, department FROM student_records WHERE id = ?",
                inlineMapper, id);
        return result.stream().findFirst();
    }

    // ---------- TYPE 3: BeanPropertyRowMapper (automatic) ----------
    // Matches columns to properties by name; full_name is matched to fullName automatically.
    public List<Student> findAllAuto() {
        return jdbcTemplate.query(
                "SELECT id, full_name, email, department FROM student_records ORDER BY id",
                new BeanPropertyRowMapper<>(Student.class));
    }

    // ---------- TYPE 4: SingleColumnRowMapper (one column -> simple values) ----------
    public List<String> findAllNames() {
        return jdbcTemplate.query(
                "SELECT full_name FROM student_records ORDER BY id",
                new SingleColumnRowMapper<>(String.class));
    }

    // ---------- TYPE 5: ResultSetExtractor (whole ResultSet -> one object) ----------
    // You loop through the rows yourself and build ONE result: a Map of department -> students.
    public Map<String, List<Student>> groupByDepartment() {
        StudentRowMapper rowMapper = new StudentRowMapper();

        ResultSetExtractor<Map<String, List<Student>>> extractor = rs -> {
            Map<String, List<Student>> grouped = new LinkedHashMap<>();
            int rowNum = 0;
            while (rs.next()) {
                Student student = rowMapper.mapRow(rs, rowNum++);
                grouped.computeIfAbsent(student.getDepartment(), key -> new ArrayList<>()).add(student);
            }
            return grouped;
        };

        return jdbcTemplate.query(
                "SELECT id, full_name, email, department FROM student_records ORDER BY department, id",
                extractor);
    }
}
