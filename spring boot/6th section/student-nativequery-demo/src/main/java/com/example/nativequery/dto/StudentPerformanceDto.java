package com.example.nativequery.dto;

import java.math.BigDecimal;

// A normal Java class holding one row of the performance report.
public class StudentPerformanceDto {

    private final Long id;
    private final String name;
    private final String department;
    private final int marks;
    private final String grade;
    private final long departmentRank;
    private final BigDecimal differenceFromAverage;

    public StudentPerformanceDto(Long id, String name, String department, int marks,
                                 String grade, long departmentRank, BigDecimal differenceFromAverage) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.marks = marks;
        this.grade = grade;
        this.departmentRank = departmentRank;
        this.differenceFromAverage = differenceFromAverage;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public int getMarks() { return marks; }
    public String getGrade() { return grade; }
    public long getDepartmentRank() { return departmentRank; }
    public BigDecimal getDifferenceFromAverage() { return differenceFromAverage; }
}
