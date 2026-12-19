package com.example.nativequery.repository;

import com.example.nativequery.dto.StudentPerformanceDto;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// A plain class (not an interface). We run the native SQL ourselves with EntityManager
// and convert every row into a StudentPerformanceDto object.
@Repository
public class StudentReportRepository {

    private static final String PERFORMANCE_SQL = """
            SELECT id, name, department, marks,
                   CASE WHEN marks >= 90 THEN 'A'
                        WHEN marks >= 75 THEN 'B'
                        WHEN marks >= 60 THEN 'C'
                        ELSE 'D' END AS grade,
                   RANK() OVER (PARTITION BY department ORDER BY marks DESC) AS departmentRank,
                   ROUND(marks - AVG(marks) OVER (PARTITION BY department), 1) AS differenceFromAverage
            FROM students
            ORDER BY department, departmentRank
            """;

    private final EntityManager entityManager;

    public StudentReportRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @SuppressWarnings("unchecked")
    public List<StudentPerformanceDto> findPerformanceReport() {
        // Each row comes back as an Object[] in the same order as the SELECT columns
        List<Object[]> rows = entityManager.createNativeQuery(PERFORMANCE_SQL).getResultList();

        List<StudentPerformanceDto> report = new ArrayList<>();
        for (Object[] row : rows) {
            report.add(new StudentPerformanceDto(
                    ((Number) row[0]).longValue(),        // id
                    (String) row[1],                      // name
                    (String) row[2],                      // department
                    ((Number) row[3]).intValue(),         // marks
                    (String) row[4],                      // grade
                    ((Number) row[5]).longValue(),        // departmentRank
                    new BigDecimal(row[6].toString())));  // differenceFromAverage
        }
        return report;
    }
}
