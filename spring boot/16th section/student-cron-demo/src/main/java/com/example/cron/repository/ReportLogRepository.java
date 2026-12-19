package com.example.cron.repository;

import com.example.cron.entity.ReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportLogRepository extends JpaRepository<ReportLog, Long> {

    List<ReportLog> findTop20ByOrderByIdDesc();

    List<ReportLog> findTop20ByReportTypeOrderByIdDesc(String reportType);
}
