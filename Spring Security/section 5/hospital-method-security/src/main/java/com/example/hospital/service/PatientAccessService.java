package com.example.hospital.service;

import com.example.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;

/**
 * Custom permission checker, used inside SpEL as @patientAccess.isAssignedDoctor(...)
 */
@Service("patientAccess")
public class PatientAccessService {

    private final PatientRepository patientRepository;

    public PatientAccessService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public boolean isAssignedDoctor(Long patientId, String username) {
        if (patientId == null || username == null) {
            return false;
        }
        return patientRepository.findById(patientId)
                .map(patient -> username.equals(patient.getAssignedDoctor()))
                .orElse(false);
    }
}
