package com.example.aisummary.repository;

import com.example.aisummary.entity.SummaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SummaryRecordRepository extends JpaRepository<SummaryRecord, Long> {

    List<SummaryRecord> findTop20ByOrderByCreatedAtDesc();
}
