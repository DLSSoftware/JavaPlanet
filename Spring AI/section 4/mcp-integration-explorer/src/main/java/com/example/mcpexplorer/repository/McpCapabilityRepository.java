package com.example.mcpexplorer.repository;

import com.example.mcpexplorer.entity.McpCapability;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface McpCapabilityRepository extends JpaRepository<McpCapability, Long> {

    List<McpCapability> findByServerId(Long serverId);

    List<McpCapability> findByServerIdAndType(Long serverId, String type);

    Optional<McpCapability> findFirstByServerIdAndTypeAndName(Long serverId, String type, String name);
}
