package com.example.dashboard.service;

import com.example.dashboard.repository.MonitoredServiceRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

// Custom health check: appears under "monitoredServices" in /actuator/health
@Component("monitoredServices")
public class MonitoredServicesHealthIndicator implements HealthIndicator {

    private final MonitoredServiceRepository repository;

    public MonitoredServicesHealthIndicator(MonitoredServiceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Health health() {
        long total = repository.count();
        long down = repository.countByStatus("DOWN");
        return Health.up()
                .withDetail("totalServices", total)
                .withDetail("downServices", down)
                .build();
    }
}
