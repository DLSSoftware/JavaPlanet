package com.example.mcpexplorer.repository;

import com.example.mcpexplorer.entity.McpServer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface McpServerRepository extends JpaRepository<McpServer, Long> {

    boolean existsByName(String name);
}
