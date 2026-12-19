package com.example.travelassistant.repository;

import com.example.travelassistant.entity.ToolSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ToolSettingRepository extends JpaRepository<ToolSetting, Long> {

    Optional<ToolSetting> findByToolName(String toolName);

    List<ToolSetting> findByEnabledTrue();
}
