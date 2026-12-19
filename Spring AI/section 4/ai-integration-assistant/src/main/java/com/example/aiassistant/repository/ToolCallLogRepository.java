package com.example.aiassistant.repository;

import com.example.aiassistant.entity.ToolCallLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ToolCallLogRepository extends JpaRepository<ToolCallLog, Long> {

    List<ToolCallLog> findAllByOrderByIdDesc();
}
