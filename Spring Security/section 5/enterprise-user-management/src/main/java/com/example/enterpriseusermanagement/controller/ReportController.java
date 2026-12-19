package com.example.enterpriseusermanagement.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReportController {

    @GetMapping("/reports")
    @PreAuthorize("hasAuthority('REPORT_VIEW')")
    public Map<String, Object> getReports() {
        return Map.of("reports", List.of("Monthly Attendance", "Payroll Summary", "Leave Balance"));
    }
}
