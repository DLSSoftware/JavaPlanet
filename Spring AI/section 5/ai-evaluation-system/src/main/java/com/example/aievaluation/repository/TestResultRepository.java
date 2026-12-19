package com.example.aievaluation.repository;

import com.example.aievaluation.entity.TestResult;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findByRunId(Long runId);

    List<TestResult> findByRunIdAndPassedFalse(Long runId);
}
