package com.example.dashboard.repository;

import com.example.dashboard.entity.MonitoredService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredServiceRepository extends JpaRepository<MonitoredService, Long> {

    long countByStatus(String status);
}
