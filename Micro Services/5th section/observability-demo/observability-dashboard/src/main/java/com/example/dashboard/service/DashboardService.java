package com.example.dashboard.service;

import com.example.dashboard.entity.MonitoredService;
import com.example.dashboard.repository.MonitoredServiceRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final MonitoredServiceRepository repository;
    private final RestTemplate restTemplate;
    private final MeterRegistry meterRegistry;
    private final String inventoryUrl;

    // RestTemplateBuilder is auto-instrumented, so trace headers are sent with every outgoing call
    public DashboardService(MonitoredServiceRepository repository,
                            RestTemplateBuilder restTemplateBuilder,
                            MeterRegistry meterRegistry,
                            @Value("${inventory.service.url}") String inventoryUrl) {
        this.repository = repository;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(3))
                .build();
        this.meterRegistry = meterRegistry;
        this.inventoryUrl = inventoryUrl;
    }

    public MonitoredService register(MonitoredService service) {
        service.setId(null);
        service.setStatus("UNKNOWN");
        return repository.save(service);
    }

    public List<MonitoredService> getAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<MonitoredService> checkAll() {
        return repository.findAll().stream().map(this::check).toList();
    }

    private MonitoredService check(MonitoredService service) {
        long start = System.currentTimeMillis();
        String status;
        try {
            ResponseEntity<String> response =
                    restTemplate.getForEntity(service.getUrl() + "/actuator/health", String.class);
            status = response.getStatusCode().is2xxSuccessful() ? "UP" : "DOWN";
        } catch (Exception ex) {
            status = "DOWN";
            log.warn("Health check failed for {}: {}", service.getName(), ex.getMessage());
        }
        service.setStatus(status);
        service.setResponseTimeMs(System.currentTimeMillis() - start);
        service.setLastChecked(LocalDateTime.now());

        // Custom metric: visible at /actuator/metrics/dashboard.health.checks
        meterRegistry.counter("dashboard.health.checks",
                "service", service.getName(), "result", status).increment();

        log.info("Health check: {} is {} ({} ms)", service.getName(), status, service.getResponseTimeMs());
        return repository.save(service);
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", repository.count());
        summary.put("up", repository.countByStatus("UP"));
        summary.put("down", repository.countByStatus("DOWN"));
        summary.put("services", repository.findAll());
        return summary;
    }

    // Calls inventory-service so ONE trace spans two microservices
    @SuppressWarnings("unchecked")
    public Map<String, Object> traceDemo(String item) {
        log.info("Trace demo started for item {}", item);
        Map<String, Object> stock =
                restTemplate.getForObject(inventoryUrl + "/api/inventory/" + item, Map.class);
        log.info("Trace demo finished for item {}", item);
        return stock;
    }
}
