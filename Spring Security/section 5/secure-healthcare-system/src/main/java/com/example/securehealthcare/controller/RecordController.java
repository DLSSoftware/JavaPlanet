package com.example.securehealthcare.controller;

import com.example.securehealthcare.entity.PatientRecord;
import com.example.securehealthcare.service.PatientRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class RecordController {

    private final PatientRecordService recordService;

    public RecordController(PatientRecordService recordService) {
        this.recordService = recordService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<PatientRecord> createRecord(@Valid @RequestBody PatientRecord record,
                                                      Authentication authentication) {
        PatientRecord saved = recordService.createRecord(record, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public List<PatientRecord> getAllRecords(Authentication authentication) {
        return recordService.getAllRecords(authentication.getName());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    public List<PatientRecord> getMyRecords(Authentication authentication) {
        return recordService.getMyRecords(authentication.getName());
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('DOCTOR')")
    public List<PatientRecord> search(@RequestParam String diagnosis, Authentication authentication) {
        return recordService.searchByDiagnosis(diagnosis, authentication.getName());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
    public PatientRecord getRecord(@PathVariable Long id, Authentication authentication) {
        return recordService.getRecord(id, authentication);
    }
}
