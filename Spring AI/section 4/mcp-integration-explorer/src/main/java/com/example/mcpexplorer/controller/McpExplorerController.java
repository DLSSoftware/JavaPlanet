package com.example.mcpexplorer.controller;

import com.example.mcpexplorer.entity.McpCapability;
import com.example.mcpexplorer.entity.McpMessageLog;
import com.example.mcpexplorer.entity.McpServer;
import com.example.mcpexplorer.service.McpExplorerService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mcp")
public class McpExplorerController {

    private final McpExplorerService service;

    public McpExplorerController(McpExplorerService service) {
        this.service = service;
    }

    @GetMapping("/architecture")
    public Map<String, Object> architecture() {
        return service.architecture();
    }

    @PostMapping("/servers")
    public ResponseEntity<McpServer> registerServer(@RequestBody McpServer server) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registerServer(server));
    }

    @GetMapping("/servers")
    public List<McpServer> listServers() {
        return service.listServers();
    }

    @GetMapping("/servers/{serverId}")
    public McpServer getServer(@PathVariable Long serverId) {
        return service.getServer(serverId);
    }

    @PostMapping("/servers/{serverId}/capabilities")
    public ResponseEntity<McpCapability> addCapability(@PathVariable Long serverId,
                                                       @RequestBody McpCapability capability) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addCapability(serverId, capability));
    }

    @GetMapping("/servers/{serverId}/capabilities")
    public List<McpCapability> listCapabilities(@PathVariable Long serverId,
                                                @RequestParam(required = false) String type) {
        return service.listCapabilities(serverId, type);
    }

    @PostMapping("/servers/{serverId}/rpc")
    public Map<String, Object> rpc(@PathVariable Long serverId, @RequestBody Map<String, Object> request) {
        return service.handleRpc(serverId, request);
    }

    @PostMapping("/servers/{serverId}/workflow")
    public Map<String, Object> workflow(@PathVariable Long serverId,
                                        @RequestBody(required = false) Map<String, Object> body) {
        return service.runWorkflow(serverId, body);
    }

    @GetMapping("/servers/{serverId}/logs")
    public List<McpMessageLog> logs(@PathVariable Long serverId) {
        return service.listLogs(serverId);
    }
}
