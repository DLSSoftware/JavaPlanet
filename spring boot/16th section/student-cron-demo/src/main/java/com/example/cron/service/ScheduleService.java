package com.example.cron.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Helps you SEE what a cron expression means: lists the configured jobs and previews run times
@Service
public class ScheduleService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss z");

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

    // The next run times of a cron expression
    public List<String> preview(String cron, String zoneName, int count) {
        if (cron == null || !CronExpression.isValidExpression(cron)) {
            throw new IllegalArgumentException("Invalid cron expression: '" + cron
                    + "'. Use 6 fields: second minute hour day-of-month month day-of-week");
        }
        ZoneId zoneId;
        try {
            zoneId = ZoneId.of(zoneName == null || zoneName.isBlank() ? zone : zoneName);
        } catch (DateTimeException ex) {
            throw new IllegalArgumentException("Invalid time zone: " + zoneName);
        }

        CronExpression expression = CronExpression.parse(cron);
        List<String> times = new ArrayList<>();
        ZonedDateTime next = ZonedDateTime.now(zoneId);
        for (int i = 0; i < Math.min(Math.max(count, 1), 20); i++) {
            next = expression.next(next);
            if (next == null) {
                break;
            }
            times.add(next.format(FORMAT));
        }
        return times;
    }

    // Every configured job with its cron expression and its next 3 run times
    public List<Map<String, Object>> listJobs() {
        List<Map<String, Object>> jobs = new ArrayList<>();
        jobs.add(job("DAILY", "Student report every day", dailyCron));
        jobs.add(job("WEEKLY", "Weekly summary", weeklyCron));
        jobs.add(job("OFFICE_HOURS", "Hourly snapshot in office hours", officeHoursCron));
        jobs.add(job("MONTHLY", "Month-end report", monthlyCron));
        return jobs;
    }

    private Map<String, Object> job(String name, String description, String cron) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("job", name);
        info.put("description", description);
        info.put("cron", cron);
        info.put("zone", zone);
        if ("-".equals(cron)) {
            info.put("status", "DISABLED");
        } else {
            info.put("status", "ENABLED");
            info.put("nextRuns", preview(cron, zone, 3));
        }
        return info;
    }
}
