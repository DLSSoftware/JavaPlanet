package com.example.multimodal.repository;

import com.example.multimodal.entity.AnalysisRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnalysisRecordRepository extends JpaRepository<AnalysisRecord, Long> {

    List<AnalysisRecord> findAllByOrderByIdDesc();

    List<AnalysisRecord> findByInputTypeOrderByIdDesc(String inputType);
}
