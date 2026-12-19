package com.example.scheduler.repository;

import com.example.scheduler.entity.DailyReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyReportRepository extends JpaRepository<DailyReport, Long> {

    Optional<DailyReport> findByReportDate(LocalDate reportDate);

    Optional<DailyReport> findFirstByOrderByReportDateDesc();

    List<DailyReport> findAllByOrderByReportDateDesc();

    long deleteByReportDateBefore(LocalDate date);
}
