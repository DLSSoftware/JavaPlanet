package com.example.securehealthcare.repository;

import com.example.securehealthcare.entity.PatientRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PatientRecordRepository extends JpaRepository<PatientRecord, Long> {

    List<PatientRecord> findByOwnerUsername(String ownerUsername);

    // Parameter binding (:diagnosis) keeps user input as data, so SQL injection is not possible.
    // NEVER build the query by joining strings.
    @Query("SELECT r FROM PatientRecord r WHERE LOWER(r.diagnosis) LIKE LOWER(CONCAT('%', :diagnosis, '%'))")
    List<PatientRecord> searchByDiagnosis(@Param("diagnosis") String diagnosis);
}
