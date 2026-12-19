package com.example.processautomation.repository;

import com.example.processautomation.entity.WorkflowStep;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, Long> {

    List<WorkflowStep> findByRunIdOrderByStepNoAsc(Long runId);
}
