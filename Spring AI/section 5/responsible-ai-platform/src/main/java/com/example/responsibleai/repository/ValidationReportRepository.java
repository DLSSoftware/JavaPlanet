package com.example.responsibleai.repository;

import com.example.responsibleai.entity.ValidationReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ValidationReportRepository extends JpaRepository<ValidationReport, Long> {

    List<ValidationReport> findAllByOrderByCreatedAtDesc();

    @Query("select r.status, count(r) from ValidationReport r group by r.status")
    List<Object[]> countByStatus();
}
