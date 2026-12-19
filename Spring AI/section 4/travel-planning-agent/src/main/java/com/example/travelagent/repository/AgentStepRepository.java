package com.example.travelagent.repository;

import com.example.travelagent.entity.AgentStep;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentStepRepository extends JpaRepository<AgentStep, Long> {

    List<AgentStep> findByPlanIdOrderByStepNoAsc(Long planId);

    int countByPlanId(Long planId);
}
