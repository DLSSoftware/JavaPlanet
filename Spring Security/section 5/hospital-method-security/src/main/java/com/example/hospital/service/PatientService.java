package com.example.hospital.service;

import com.example.hospital.entity.Patient;
import com.example.hospital.repository.PatientRepository;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreFilter;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // 1. @PreAuthorize with a role: only ADMIN can register patients
    @PreAuthorize("hasRole('ADMIN')")
    public Patient registerPatient(Patient patient) {
        patient.setId(null);
        patient.setStatus("ADMITTED");
        return patientRepository.save(patient);
    }

    // 2. @PostFilter: ADMIN and NURSE see everyone, a DOCTOR sees only own patients
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','NURSE')")
    @PostFilter("hasAnyRole('ADMIN','NURSE') or filterObject.assignedDoctor == authentication.name")
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    // 3. @PostAuthorize: the decision uses the returned object
    @PostAuthorize("hasAnyRole('ADMIN','NURSE') or returnObject.assignedDoctor == authentication.name")
    public Patient getPatientById(Long id) {
        return findOrThrow(id);
    }

    // 4. @PreAuthorize with method argument (#id) and a custom bean permission check
    @PreAuthorize("hasRole('DOCTOR') and @patientAccess.isAssignedDoctor(#id, authentication.name)")
    public Patient updateDiagnosis(Long id, Patient update) {
        Patient patient = findOrThrow(id);
        patient.setDiagnosis(update.getDiagnosis());
        patient.setTreatmentNotes(update.getTreatmentNotes());
        return patientRepository.save(patient);
    }

    // 5. Combined rule: any NURSE, or the assigned DOCTOR
    @PreAuthorize("hasRole('NURSE') or (hasRole('DOCTOR') and @patientAccess.isAssignedDoctor(#id, authentication.name))")
    public Patient updateVitals(Long id, Patient update) {
        Patient patient = findOrThrow(id);
        patient.setVitals(update.getVitals());
        return patientRepository.save(patient);
    }

    // 6. hasAuthority: permission based, not role based
    @PreAuthorize("hasAuthority('PATIENT_DELETE')")
    public void deletePatient(Long id) {
        findOrThrow(id);
        patientRepository.deleteById(id);
    }

    // 7. @Secured (roles must carry the ROLE_ prefix)
    @Secured({"ROLE_ADMIN", "ROLE_DOCTOR"})
    public long countPatients() {
        return patientRepository.count();
    }

    // 8. @RolesAllowed (JSR-250, no ROLE_ prefix)
    @RolesAllowed({"ADMIN", "NURSE"})
    public List<Patient> getPatientsByWard(String ward) {
        return patientRepository.findByWard(ward);
    }

    // 9. @PreFilter: ids the doctor is not assigned to are removed before the method runs
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    @PreFilter("hasRole('ADMIN') or @patientAccess.isAssignedDoctor(filterObject, authentication.name)")
    public int dischargePatients(List<Long> ids) {
        for (Long id : ids) {
            Patient patient = findOrThrow(id);
            patient.setStatus("DISCHARGED");
            patientRepository.save(patient);
        }
        return ids.size();
    }

    private Patient findOrThrow(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found: " + id));
    }
}
