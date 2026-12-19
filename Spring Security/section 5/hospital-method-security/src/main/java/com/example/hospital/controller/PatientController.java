package com.example.hospital.controller;

import com.example.hospital.entity.Patient;
import com.example.hospital.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping("/me")
    public Map<String, Object> whoAmI(Authentication authentication) {
        return Map.of("username", authentication.getName(),
                "authorities", authentication.getAuthorities().toString());
    }

    @PostMapping("/patients")
    public ResponseEntity<Patient> register(@RequestBody Patient patient) {
        return ResponseEntity.status(HttpStatus.CREATED).body(patientService.registerPatient(patient));
    }

    @GetMapping("/patients")
    public List<Patient> getAll() {
        return patientService.getAllPatients();
    }

    @GetMapping("/patients/{id}")
    public Patient getById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    @PutMapping("/patients/{id}/diagnosis")
    public Patient updateDiagnosis(@PathVariable Long id, @RequestBody Patient update) {
        return patientService.updateDiagnosis(id, update);
    }

    @PutMapping("/patients/{id}/vitals")
    public Patient updateVitals(@PathVariable Long id, @RequestBody Patient update) {
        return patientService.updateVitals(id, update);
    }

    @DeleteMapping("/patients/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        patientService.deletePatient(id);
        return Map.of("message", "Patient " + id + " deleted");
    }

    @GetMapping("/patients/count")
    public Map<String, Long> count() {
        return Map.of("totalPatients", patientService.countPatients());
    }

    @GetMapping("/patients/ward/{ward}")
    public List<Patient> byWard(@PathVariable String ward) {
        return patientService.getPatientsByWard(ward);
    }

    @PostMapping("/patients/discharge")
    public Map<String, Integer> discharge(@RequestBody List<Long> ids) {
        return Map.of("dischargedCount", patientService.dischargePatients(ids));
    }
}
