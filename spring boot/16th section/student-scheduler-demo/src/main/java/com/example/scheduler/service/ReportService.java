package com.example.scheduler.service;

import com.example.scheduler.entity.DailyReport;
import com.example.scheduler.repository.DailyReportRepository;
import com.example.scheduler.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final StudentRepository studentRepository;
    private final DailyReportRepository reportRepository;

    @Value("${app.report.keep-days}")
    private int keepDays;

    public ReportService(StudentRepository studentRepository, DailyReportRepository reportRepository) {
        this.studentRepository = studentRepository;
        this.reportRepository = reportRepository;
    }

    // ==================================================================
    // JOB 1 - CRON: generate the daily Student report
    // Cron = second minute hour day-of-month month day-of-week
    // The expression is read from application.properties (app.report.cron)
    // Add  zone = "Asia/Kolkata"  to run in a specific time zone.
    // ==================================================================
    @Scheduled(cron = "${app.report.cron}")
    public void scheduledDailyReport() {
        log.info("[CRON] Daily report job started");
        try {
            DailyReport report = generateDailyReport("SCHEDULER");
            log.info("[CRON] Daily report ready for {}: total={}, new today={}, average marks={}",
                    report.getReportDate(), report.getTotalStudents(),
                    report.getNewStudentsToday(), report.getAverageMarks());
        } catch (Exception ex) {
            // An exception must be caught here, otherwise it is only logged by Spring's error handler
            log.error("[CRON] Daily report job failed", ex);
        }
    }

    // ==================================================================
    // JOB 2 - FIXED RATE: runs every N ms, measured from the START of the previous run
    // initialDelay = wait before the very first run
    // ==================================================================
    @Scheduled(fixedRateString = "${app.schedule.stats-rate-ms}",
               initialDelayString = "${app.schedule.initial-delay-ms}")
    public void logStatistics() {
        log.debug("[FIXED RATE] Students in database right now: {}", studentRepository.count());
    }

    // ==================================================================
    // JOB 3 - FIXED DELAY: waits N ms AFTER the previous run FINISHED
    // Use it when runs must never overlap
    // ==================================================================
    @Scheduled(fixedDelayString = "${app.schedule.cleanup-delay-ms}",
               initialDelayString = "${app.schedule.initial-delay-ms}")
    @Transactional
    public void purgeOldReports() {
        LocalDate limit = LocalDate.now().minusDays(keepDays);
        long deleted = reportRepository.deleteByReportDateBefore(limit);
        log.debug("[FIXED DELAY] Cleanup finished - {} report(s) older than {} deleted", deleted, limit);
    }

    // ==================================================================
    // The actual report logic - used by the cron job AND by the manual API
    // ==================================================================
    @Transactional
    public DailyReport generateDailyReport(String generatedBy) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        long total = studentRepository.count();
        long newToday = studentRepository.countByCreatedAtBetween(startOfDay, endOfDay);
        Double average = studentRepository.findAverageMarks();

        List<String> parts = new ArrayList<>();
        for (Object[] row : studentRepository.countStudentsByCourse()) {
            parts.add((row[0] == null ? "Not set" : row[0]) + "=" + row[1]);
        }

        // One report per day: update today's report if it already exists
        Optional<DailyReport> existing = reportRepository.findByReportDate(today);
        DailyReport report = existing.orElseGet(DailyReport::new);
        report.setReportDate(today);
        report.setTotalStudents(total);
        report.setNewStudentsToday(newToday);
        report.setAverageMarks(average == null ? null : Math.round(average * 100.0) / 100.0);
        report.setCourseSummary(String.join(", ", parts));
        report.setGeneratedAt(LocalDateTime.now());
        report.setGeneratedBy(generatedBy);

        log.debug("{} report for {}", existing.isPresent() ? "Updating" : "Creating", today);
        return reportRepository.save(report);
    }

    public List<DailyReport> getAllReports() {
        return reportRepository.findAllByOrderByReportDateDesc();
    }

    public Optional<DailyReport> getLatestReport() {
        return reportRepository.findFirstByOrderByReportDateDesc();
    }
}
