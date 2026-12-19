package com.example.securehealthcare.service;

import com.example.securehealthcare.entity.AppUser;
import com.example.securehealthcare.entity.PatientRecord;
import com.example.securehealthcare.repository.AppUserRepository;
import com.example.securehealthcare.repository.PatientRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PatientRecordService {

    // Audit trail: who did what. Medical details are never written to the log.
    private static final Logger audit = LoggerFactory.getLogger("AUDIT");

    private final PatientRecordRepository recordRepository;
    private final AppUserRepository userRepository;

    public PatientRecordService(PatientRecordRepository recordRepository, AppUserRepository userRepository) {
        this.recordRepository = recordRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PatientRecord createRecord(PatientRecord request, String doctorUsername) {
        AppUser patient = userRepository.findByUsername(request.getOwnerUsername())
                .filter(user -> "PATIENT".equals(user.getRole()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "ownerUsername must be an existing patient"));

        // Fields are copied one by one, so a client cannot set id or createdBy
        PatientRecord record = new PatientRecord();
        record.setOwnerUsername(patient.getUsername());
        record.setPatientName(request.getPatientName());
        record.setDiagnosis(request.getDiagnosis());
        record.setNotes(request.getNotes());
        record.setCreatedBy(doctorUsername);

        PatientRecord saved = recordRepository.save(record);
        audit.info("RECORD_CREATED recordId={} by={}", saved.getId(), doctorUsername);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<PatientRecord> getAllRecords(String username) {
        audit.info("RECORD_LIST by={}", username);
        return recordRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<PatientRecord> getMyRecords(String username) {
        audit.info("RECORD_LIST_OWN by={}", username);
        return recordRepository.findByOwnerUsername(username);
    }

    /** IDOR protection: a patient may open only their own record, a doctor may open any. */
    @Transactional(readOnly = true)
    public PatientRecord getRecord(Long id, Authentication authentication) {
        PatientRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));

        boolean isDoctor = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_DOCTOR"));

        if (!isDoctor && !record.getOwnerUsername().equals(authentication.getName())) {
            audit.warn("ACCESS_DENIED recordId={} by={}", id, authentication.getName());
            throw new AccessDeniedException("Access denied");
        }
        audit.info("RECORD_VIEWED recordId={} by={}", id, authentication.getName());
        return record;
    }

    @Transactional(readOnly = true)
    public List<PatientRecord> searchByDiagnosis(String diagnosis, String username) {
        if (diagnosis == null || diagnosis.isBlank() || diagnosis.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "diagnosis must be 1 to 50 characters");
        }
        audit.info("RECORD_SEARCH by={}", username);
        return recordRepository.searchByDiagnosis(diagnosis);
    }
}
