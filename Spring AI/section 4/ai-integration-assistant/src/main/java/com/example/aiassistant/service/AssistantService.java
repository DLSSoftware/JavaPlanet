package com.example.aiassistant.service;

import com.example.aiassistant.entity.ToolCallLog;
import com.example.aiassistant.repository.ToolCallLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Talks to every connected MCP server through the McpSyncClient objects that
 * Spring AI creates from the spring.ai.mcp.client.* properties.
 */
@Service
public class AssistantService {

    private final List<McpSyncClient> mcpClients;
    private final ToolCallLogRepository logRepository;
    private final ObjectMapper objectMapper;

    public AssistantService(List<McpSyncClient> mcpClients,
                            ToolCallLogRepository logRepository,
                            ObjectMapper objectMapper) {
        this.mcpClients = mcpClients;
        this.logRepository = logRepository;
        this.objectMapper = objectMapper;
    }

    // ---------------------------------------------------------------
    // Discovery
    // ---------------------------------------------------------------

    public List<Map<String, Object>> listServers() {
        List<Map<String, Object>> servers = new ArrayList<>();
        for (McpSyncClient client : mcpClients) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("serverName", serverName(client));
            row.put("toolCount", client.listTools().tools().size());
            servers.add(row);
        }
        return servers;
    }

    public List<Map<String, Object>> listTools() {
        List<Map<String, Object>> tools = new ArrayList<>();
        for (McpSyncClient client : mcpClients) {
            String server = serverName(client);
            for (McpSchema.Tool tool : client.listTools().tools()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("serverName", server);
                row.put("toolName", tool.name());
                row.put("description", tool.description());
                row.put("inputSchema", tool.inputSchema());
                tools.add(row);
            }
        }
        return tools;
    }

    // ---------------------------------------------------------------
    // Tool calling
    // ---------------------------------------------------------------

    public Map<String, Object> callTool(String serverName, String toolName, Map<String, Object> arguments) {
        if (toolName == null || toolName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "toolName is required");
        }
        Map<String, Object> toolArguments = arguments == null ? new HashMap<String, Object>() : arguments;

        McpSyncClient target = null;
        String targetName = null;
        for (McpSyncClient client : mcpClients) {
            String name = serverName(client);
            if (serverName != null && !serverName.isBlank() && !name.equalsIgnoreCase(serverName)) {
                continue;
            }
            boolean hasTool = false;
            for (McpSchema.Tool tool : client.listTools().tools()) {
                if (tool.name().equals(toolName)) {
                    hasTool = true;
                    break;
                }
            }
            if (hasTool) {
                target = client;
                targetName = name;
                break;
            }
        }
        if (target == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No connected MCP server offers the tool: " + toolName);
        }

        boolean success;
        List<String> output = new ArrayList<>();
        try {
            McpSchema.CallToolResult result = target.callTool(new McpSchema.CallToolRequest(toolName, toolArguments));
            for (McpSchema.Content content : result.content()) {
                if (content instanceof McpSchema.TextContent) {
                    output.add(((McpSchema.TextContent) content).text());
                }
            }
            success = !Boolean.TRUE.equals(result.isError());
        } catch (Exception e) {
            success = false;
            output.add("Tool call failed: " + e.getMessage());
        }

        saveLog(targetName, toolName, toolArguments, String.join("\n", output), success);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("serverName", targetName);
        response.put("toolName", toolName);
        response.put("success", success);
        response.put("output", output);
        return response;
    }

    // Combines two tools into one answer: the assistant's multi-step workflow
    public Map<String, Object> studentOverview(Long studentId) {
        Map<String, Object> student = callTool(null, "get_student", mapOf("studentId", studentId));
        Map<String, Object> enrollments = callTool(null, "get_student_enrollments", mapOf("studentId", studentId));

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("studentId", studentId);
        overview.put("student", student);
        overview.put("enrollments", enrollments);
        return overview;
    }

    public List<ToolCallLog> history() {
        return logRepository.findAllByOrderByIdDesc();
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private Map<String, Object> mapOf(String key, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    private String serverName(McpSyncClient client) {
        try {
            McpSchema.Implementation info = client.getServerInfo();
            return info == null || info.name() == null ? "unknown" : info.name();
        } catch (Exception e) {
            return "unknown";
        }
    }

    private void saveLog(String serverName, String toolName, Map<String, Object> arguments,
                         String resultText, boolean success) {
        ToolCallLog log = new ToolCallLog();
        log.setServerName(serverName);
        log.setToolName(toolName);
        log.setArgumentsJson(toJson(arguments));
        log.setResultText(resultText);
        log.setSuccess(success);
        log.setCalledAt(LocalDateTime.now());
        logRepository.save(log);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }
}
