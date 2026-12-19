package com.example.nativequery.projection;

import java.math.BigDecimal;

public interface StudentPerformance {

    Long getId();
    String getName();
    String getDepartment();
    Integer getMarks();
    String getGrade();                      // alias: grade
    Long getDepartmentRank();               // alias: departmentRank
    BigDecimal getDifferenceFromAverage();  // alias: differenceFromAverage
}
