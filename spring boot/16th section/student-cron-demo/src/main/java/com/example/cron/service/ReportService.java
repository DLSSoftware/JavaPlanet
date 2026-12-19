package com.example.cron.service;

import com.example.cron.entity.ReportLog;
import com.example.cron.repository.ReportLogRepository;
import com.example.cron.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final StudentRepository studentRepository;
    private final ReportLogRepository reportLogRepository;

    // The same properties that drive the @Scheduled annotations (kept here to store them in the report rows)
    @Value("${app.cron.zone}")
    private String zone;

    @Value("${app.cron.daily}")
    private String dailyCron;

    @Value("${app.cron.weekly}")
    private String weeklyCron;

    @Value("${app.cron.office-hours}")
    private String officeHoursCron;

    @Value("${app.cron.monthly}")
    private String monthlyCron;

    public ReportService(StudentRepository studentRepository, ReportLogRepository reportLogRepository) {
        this.studentRepository = studentRepository;
        this.reportLogRepository = reportLogRepository;
    }

    // ==================================================================
    // JOB 1 - THE EXPERIMENT: daily Student report at a specific time
    //   0 30 8 * * *   ->   second 0, minute 30, hour 8, every day, every month, every weekday
    //   zone = the time zone in which "8:30" is measured
    // ==================================================================
    @Scheduled(cron = "${app.cron.daily}", zone = "${app.cron.zone}")
    public void dailyReport() {
        runJob("DAILY", dailyCron);
    }

    // JOB 2 - every Monday at 09:00
    @Scheduled(cron = "${app.cron.weekly}", zone = "${app.cron.zone}")
    public void weeklySummary() {
        runJob("WEEKLY", weeklyCron);
    }

    // JOB 3 - on the hour, 9 to 17, Monday to Friday
    @Scheduled(cron = "${app.cron.office-hours}", zone = "${app.cron.zone}")
    public void officeHoursSnapshot() {
        runJob("OFFICE_HOURS", officeHoursCron);
    }

    // JOB 4 - last day of the month at 18:00 (L = last day of the month)
    @Scheduled(cron = "${app.cron.monthly}", zone = "${app.cron.zone}")
    public void monthlyReport() {
        runJob("MONTHLY", monthlyCron);
    }

    // Common wrapper: log, run, and never let an exception escape
    private void runJob(String type, String cron) {
        log.info("[CRON] {} job fired (cron='{}', zone={})", type, cron, zone);
        try {
            ReportLog report = generate(type, cron, "CRON");
            log.info("[CRON] {} report saved: id={}, total={}, new in period={}, average marks={}",
                    type, report.getId(), report.getTotalStudents(),
                    report.getNewStudentsInPeriod(), report.getAverageMarks());
        } catch (Exception ex) {
            log.error("[CRON] {} job failed", type, ex);
        }
    }

    // ==================================================================
    // Report logic - used by the cron jobs AND by the manual API
    // ==================================================================
    public ReportLog generate(String type, String cron, String triggeredBy) {
        ZoneId zoneId = ZoneId.of(zone);
        ZonedDateTime now = ZonedDateTime.now(zoneId);

        // Start of the period this report covers, measured in the configured time zone
        Instant periodStart;
        switch (type) {
            case "WEEKLY" -> periodStart = now.minusDays(7).toInstant();
            case "OFFICE_HOURS" -> periodStart = now.minusHours(1).toInstant();
            case "MONTHLY" -> periodStart = LocalDate.now(zoneId).withDayOfMonth(1).atStartOfDay(zoneId).toInstant();
            default -> periodStart = LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant();   // DAILY
        }

        long total = studentRepository.count();
        long newInPeriod = studentRepository.countByCreatedAtBetween(periodStart, now.toInstant());
        Double average = studentRepository.findAverageMarks();

        List<String> parts = new ArrayList<>();
        for (Object[] row : studentRepository.countStudentsByCourse()) {
            parts.add((row[0] == null ? "Not set" : row[0]) + "=" + row[1]);
        }

        ReportLog report = new ReportLog();
        report.setReportType(type);
        report.setTriggeredBy(triggeredBy);
        report.setCronExpression(cron);
        report.setZone(zone);
        report.setGeneratedAt(LocalDateTime.now(zoneId));
        report.setTotalStudents(total);
        report.setNewStudentsInPeriod(newInPeriod);
        report.setAverageMarks(average == null ? null : Math.round(average * 100.0) / 100.0);
        report.setCourseSummary(String.join(", ", parts));
        return reportLogRepository.save(report);
    }

    // Manual run: same logic, uses the cron text of the matching job
    public ReportLog runManually(String type) {
        String upper = type.toUpperCase();
        String cron = switch (upper) {
            case "DAILY" -> dailyCron;
            case "WEEKLY" -> weeklyCron;
            case "OFFICE_HOURS" -> officeHoursCron;
            case "MONTHLY" -> monthlyCron;
            default -> throw new IllegalArgumentException("Unknown type: " + type
                    + ". Use DAILY, WEEKLY, OFFICE_HOURS or MONTHLY");
        };
        return generate(upper, cron, "MANUAL");
    }

    public List<ReportLog> getReports(String type) {
        if (type == null || type.isBlank()) {
            return reportLogRepository.findTop20ByOrderByIdDesc();
        }
        return reportLogRepository.findTop20ByReportTypeOrderByIdDesc(type.toUpperCase());
    }
}
