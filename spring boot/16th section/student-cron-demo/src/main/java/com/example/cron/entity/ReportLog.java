package com.example.cron.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// One row for every report run (by cron or manually)
@Entity
@Table(name = "report_logs")
public class ReportLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // DAILY, WEEKLY, OFFICE_HOURS, MONTHLY
    private String reportType;

    // CRON or MANUAL
    private String triggeredBy;

    // The cron expression of the job that produced this row
    private String cronExpression;

    private String zone;

    // Local time in the configured zone
    private LocalDateTime generatedAt;

    private long totalStudents;

    private long newStudentsInPeriod;

    private Double averageMarks;

    @Column(length = 1000)
    private String courseSummary;

    public ReportLog() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public String getTriggeredBy() { return triggeredBy; }
    public void setTriggeredBy(String triggeredBy) { this.triggeredBy = triggeredBy; }

    public String getCronExpression() { return cronExpression; }
    public void setCronExpression(String cronExpression) { this.cronExpression = cronExpression; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getNewStudentsInPeriod() { return newStudentsInPeriod; }
    public void setNewStudentsInPeriod(long newStudentsInPeriod) { this.newStudentsInPeriod = newStudentsInPeriod; }

    public Double getAverageMarks() { return averageMarks; }
    public void setAverageMarks(Double averageMarks) { this.averageMarks = averageMarks; }

    public String getCourseSummary() { return courseSummary; }
    public void setCourseSummary(String courseSummary) { this.courseSummary = courseSummary; }
}
