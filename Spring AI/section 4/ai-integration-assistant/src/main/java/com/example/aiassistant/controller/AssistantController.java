package com.example.aiassistant.controller;

import com.example.aiassistant.entity.ToolCallLog;
import com.example.aiassistant.service.AssistantService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final AssistantService service;

    public AssistantController(AssistantService service) {
        this.service = service;
    }

    @GetMapping("/servers")
    public List<Map<String, Object>> servers() {
        return service.listServers();
    }

    @GetMapping("/tools")
    public List<Map<String, Object>> tools() {
        return service.listTools();
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/tools/call")
    public Map<String, Object> callTool(@RequestBody Map<String, Object> body) {
        String serverName = body.get("serverName") == null ? null : String.valueOf(body.get("serverName"));
        String toolName = body.get("toolName") == null ? null : String.valueOf(body.get("toolName"));
        Map<String, Object> arguments = body.get("arguments") instanceof Map
                ? (Map<String, Object>) body.get("arguments") : new HashMap<String, Object>();
        return service.callTool(serverName, toolName, arguments);
    }

    @GetMapping("/students/{studentId}/overview")
    public Map<String, Object> studentOverview(@PathVariable Long studentId) {
        return service.studentOverview(studentId);
    }

    @GetMapping("/history")
    public List<ToolCallLog> history() {
        return service.history();
    }
}
