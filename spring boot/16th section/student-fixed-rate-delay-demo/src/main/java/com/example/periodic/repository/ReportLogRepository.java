package com.example.periodic.repository;

import com.example.periodic.entity.ReportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportLogRepository extends JpaRepository<ReportLog, Long> {

    List<ReportLog> findTop10ByOrderByIdDesc();
}
