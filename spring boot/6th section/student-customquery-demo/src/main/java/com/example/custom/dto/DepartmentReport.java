package com.example.custom.dto;

// A record that holds one line of the report. The JPQL query fills it through its constructor.
public record DepartmentReport(String department, Long totalStudents, Double averageMarks, Integer highestMarks) {

    public DepartmentReport {
        if (averageMarks != null) {
            averageMarks = Math.round(averageMarks * 10) / 10.0;   // 73.33333 -> 73.3
        }
    }
}
