package com.example.processautomation.repository;

import com.example.processautomation.entity.WorkflowRun;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkflowRunRepository extends JpaRepository<WorkflowRun, Long> {

    List<WorkflowRun> findAllByOrderByIdDesc();
}
