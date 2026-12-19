package com.example.rowmapping.mapper;

import com.example.rowmapping.model.Student;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

// Converts ONE row of the ResultSet into ONE Student object.
// Spring calls mapRow() once for every row and collects the results in a List.
public class StudentRowMapper implements RowMapper<Student> {

    @Override
    public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
        Student student = new Student();
        student.setId(rs.getLong("id"));
        student.setFullName(rs.getString("full_name"));   // column name -> property
        student.setEmail(rs.getString("email"));
        student.setDepartment(rs.getString("department"));
        return student;
    }
}
