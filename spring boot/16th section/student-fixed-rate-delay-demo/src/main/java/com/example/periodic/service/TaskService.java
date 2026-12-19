package com.example.periodic.service;

import com.example.periodic.entity.ReportLog;
import com.example.periodic.entity.StatusLog;
import com.example.periodic.repository.ReportLogRepository;
import com.example.periodic.repository.StatusLogRepository;
import com.example.periodic.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private static final String STATUS = "status-check (fixed rate)";
    private static final String REPORT = "student-report (fixed delay)";
    private static final String DEMO_RATE = "demo-A (fixed rate)";
    private static final String DEMO_DELAY = "demo-B (fixed delay)";

    private final StudentRepository studentRepository;
    private final StatusLogRepository statusLogRepository;
    private final ReportLogRepository reportLogRepository;

    @Value("${app.task.report-processing-ms}")
    private long reportProcessingMs;

    @Value("${app.task.report-delay-ms}")
    private long reportDelayMs;

    @Value("${app.task.demo-work-ms}")
    private long demoWorkMs;

    // ----- bookkeeping, so we can SEE the difference between the two styles -----
    private final Map<String, Long> lastStart = new ConcurrentHashMap<>();
    private final Map<String, Long> lastGapMs = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> runCount = new ConcurrentHashMap<>();
    private final AtomicBoolean paused = new AtomicBoolean(false);

    public TaskService(StudentRepository studentRepository,
                       StatusLogRepository statusLogRepository,
                       ReportLogRepository reportLogRepository) {
        this.studentRepository = studentRepository;
        this.statusLogRepository = statusLogRepository;
        this.reportLogRepository = reportLogRepository;
    }

    // ==================================================================
    // TASK 1 - FIXED RATE: application status check
    // Runs every 10 s, counted from the START of the previous run.
    // Good for light, regular checks that must keep a steady rhythm.
    // ==================================================================
    @Scheduled(fixedRateString = "${app.task.status-rate-ms}",
               initialDelayString = "${app.task.initial-delay-ms}")
    public void applicationStatusCheck() {
        if (paused.get()) {
            log.debug("[FIXED RATE] Status check skipped (tasks are paused)");
            return;
        }
        long gap = markStart(STATUS);
        log.info("[FIXED RATE] Application status check #{} started (gap since previous start: {})",
                runCount.get(STATUS).get(), gapText(gap));
        try {
            Runtime rt = Runtime.getRuntime();
            StatusLog entry = new StatusLog();
            entry.setCheckedAt(LocalDateTime.now());
            entry.setStatus("UP");
            entry.setTotalStudents(studentRepository.count());
            entry.setUsedMemoryMb((rt.totalMemory() - rt.freeMemory()) / (1024 * 1024));
            entry.setUptimeSeconds(ManagementFactory.getRuntimeMXBean().getUptime() / 1000);
            statusLogRepository.save(entry);
            log.info("[FIXED RATE] Status UP | students={} | memory={} MB | uptime={} s",
                    entry.getTotalStudents(), entry.getUsedMemoryMb(), entry.getUptimeSeconds());
        } catch (Exception ex) {
            // Always catch inside a job. If the status check cannot reach the database, the app is not healthy.
            log.error("[FIXED RATE] Status check failed", ex);
        }
    }

    // ==================================================================
    // TASK 2 - FIXED DELAY: Student report
    // The next run starts 15 s AFTER the previous run FINISHED.
    // Good for heavier jobs that must never start while the last one is still working.
    // ==================================================================
    @Scheduled(fixedDelayString = "${app.task.report-delay-ms}",
               initialDelayString = "${app.task.initial-delay-ms}")
    public void studentReport() {
        if (paused.get()) {
            log.debug("[FIXED DELAY] Student report skipped (tasks are paused)");
            return;
        }
        long gap = markStart(REPORT);
        LocalDateTime started = LocalDateTime.now();
        log.info("[FIXED DELAY] Student report #{} started (gap since previous start: {})",
                runCount.get(REPORT).get(), gapText(gap));
        try {
            sleep(reportProcessingMs);                       // pretend the report takes time

            long total = studentRepository.count();
            Double avg = studentRepository.findAverageMarks();

            List<String> parts = new ArrayList<>();
            for (Object[] row : studentRepository.countStudentsByCourse()) {
                parts.add((row[0] == null ? "Not set" : row[0]) + "=" + row[1]);
            }

            ReportLog report = new ReportLog();
            report.setStartedAt(started);
            report.setFinishedAt(LocalDateTime.now());
            report.setDurationMs(System.currentTimeMillis() - lastStart.get(REPORT));
            report.setTotalStudents(total);
            report.setAverageMarks(avg == null ? null : Math.round(avg * 100.0) / 100.0);
            report.setCourseSummary(String.join(", ", parts));
            reportLogRepository.save(report);

            log.info("[FIXED DELAY] Student report #{} FINISHED in {} ms | students={} | avg marks={} | next run starts in {} ms",
                    runCount.get(REPORT).get(), report.getDurationMs(), total, report.getAverageMarks(),
                    reportDelayMs);
        } catch (Exception ex) {
            log.error("[FIXED DELAY] Student report failed", ex);
        }
    }

    // ==================================================================
    // TASKS 3 and 4 - the same period (5 s) and the same work (2 s), only the style differs.
    // Compare the "gap since previous start" in the console:
    //   fixed rate  -> 5000 ms
    //   fixed delay -> 7000 ms  (2000 ms work + 5000 ms delay)
    // ==================================================================
    @Scheduled(fixedRateString = "${app.task.demo-period-ms}",
               initialDelayString = "${app.task.initial-delay-ms}")
    public void demoFixedRate() {
        if (paused.get()) {
            return;
        }
        long gap = markStart(DEMO_RATE);
        log.info("[DEMO A - FIXED RATE ] run #{} start | gap since previous start: {}",
                runCount.get(DEMO_RATE).get(), gapText(gap));
        sleep(demoWorkMs);
        log.info("[DEMO A - FIXED RATE ] run #{} end   | work took {} ms", runCount.get(DEMO_RATE).get(), demoWorkMs);
    }

    @Scheduled(fixedDelayString = "${app.task.demo-period-ms}",
               initialDelayString = "${app.task.initial-delay-ms}")
    public void demoFixedDelay() {
        if (paused.get()) {
            return;
        }
        long gap = markStart(DEMO_DELAY);
        log.info("[DEMO B - FIXED DELAY] run #{} start | gap since previous start: {}",
                runCount.get(DEMO_DELAY).get(), gapText(gap));
        sleep(demoWorkMs);
        log.info("[DEMO B - FIXED DELAY] run #{} end   | work took {} ms", runCount.get(DEMO_DELAY).get(), demoWorkMs);
    }

    // ==================================================================
    // Helpers used by the controller
    // ==================================================================
    public void pause() {
        paused.set(true);
        log.warn("All periodic tasks paused");
    }

    public void resume() {
        paused.set(false);
        log.warn("All periodic tasks resumed");
    }

    public boolean isPaused() {
        return paused.get();
    }

    public Map<String, Object> stats() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("paused", paused.get());
        for (String task : List.of(STATUS, REPORT, DEMO_RATE, DEMO_DELAY)) {
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("runs", runCount.containsKey(task) ? runCount.get(task).get() : 0);
            info.put("lastGapBetweenStartsMs", lastGapMs.getOrDefault(task, -1L));
            result.put(task, info);
        }
        return result;
    }

    public List<StatusLog> latestStatusLogs() {
        return statusLogRepository.findTop10ByOrderByIdDesc();
    }

    public List<ReportLog> latestReportLogs() {
        return reportLogRepository.findTop10ByOrderByIdDesc();
    }

    // Remembers when a task started and returns the time since its previous start (-1 for the first run)
    private long markStart(String task) {
        long now = System.currentTimeMillis();
        Long previous = lastStart.put(task, now);
        runCount.computeIfAbsent(task, k -> new AtomicLong()).incrementAndGet();
        long gap = previous == null ? -1 : now - previous;
        lastGapMs.put(task, gap);
        return gap;
    }

    private String gapText(long gap) {
        return gap < 0 ? "first run" : gap + " ms";
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
