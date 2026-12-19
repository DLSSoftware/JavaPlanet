package com.example.mcpexplorer.repository;

import com.example.mcpexplorer.entity.McpMessageLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface McpMessageLogRepository extends JpaRepository<McpMessageLog, Long> {

    List<McpMessageLog> findByServerIdOrderByIdAsc(Long serverId);
}
