package com.example.mcpexplorer.service;

import com.example.mcpexplorer.entity.McpCapability;
import com.example.mcpexplorer.entity.McpMessageLog;
import com.example.mcpexplorer.entity.McpServer;
import com.example.mcpexplorer.repository.McpCapabilityRepository;
import com.example.mcpexplorer.repository.McpMessageLogRepository;
import com.example.mcpexplorer.repository.McpServerRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class McpExplorerService {

    private static final String PROTOCOL_VERSION = "2025-06-18";

    private final McpServerRepository serverRepository;
    private final McpCapabilityRepository capabilityRepository;
    private final McpMessageLogRepository logRepository;
    private final ObjectMapper objectMapper;

    public McpExplorerService(McpServerRepository serverRepository,
                              McpCapabilityRepository capabilityRepository,
                              McpMessageLogRepository logRepository,
                              ObjectMapper objectMapper) {
        this.serverRepository = serverRepository;
        this.capabilityRepository = capabilityRepository;
        this.logRepository = logRepository;
        this.objectMapper = objectMapper;
    }

    // ---------------------------------------------------------------
    // Server and capability management
    // ---------------------------------------------------------------

    public McpServer registerServer(McpServer server) {
        if (server.getName() == null || server.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Server name is required");
        }
        if (serverRepository.existsByName(server.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Server name already exists");
        }
        server.setId(null);
        String transport = server.getTransport() == null || server.getTransport().isBlank()
                ? "STDIO" : server.getTransport().trim().toUpperCase();
        server.setTransport(transport);
        if (server.getVersion() == null || server.getVersion().isBlank()) {
            server.setVersion("1.0.0");
        }
        return serverRepository.save(server);
    }

    public List<McpServer> listServers() {
        return serverRepository.findAll();
    }

    public McpServer getServer(Long serverId) {
        return serverRepository.findById(serverId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "MCP server not found: " + serverId));
    }

    public McpCapability addCapability(Long serverId, McpCapability capability) {
        getServer(serverId);
        String type = capability.getType() == null ? "" : capability.getType().trim().toUpperCase();
        if (!type.equals("TOOL") && !type.equals("RESOURCE") && !type.equals("PROMPT")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "type must be TOOL, RESOURCE or PROMPT");
        }
        if (capability.getName() == null || capability.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capability name is required");
        }
        capability.setId(null);
        capability.setServerId(serverId);
        capability.setType(type);
        return capabilityRepository.save(capability);
    }

    public List<McpCapability> listCapabilities(Long serverId, String type) {
        getServer(serverId);
        if (type == null || type.isBlank()) {
            return capabilityRepository.findByServerId(serverId);
        }
        return capabilityRepository.findByServerIdAndType(serverId, type.trim().toUpperCase());
    }

    public List<McpMessageLog> listLogs(Long serverId) {
        getServer(serverId);
        return logRepository.findByServerIdOrderByIdAsc(serverId);
    }

    // ---------------------------------------------------------------
    // Architecture overview
    // ---------------------------------------------------------------

    public Map<String, Object> architecture() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("protocol", "Model Context Protocol (MCP) - JSON-RPC 2.0 based, protocol version " + PROTOCOL_VERSION);

        Map<String, String> components = new LinkedHashMap<>();
        components.put("Host", "The AI application the user works with (chat app, IDE, Spring AI application). It creates and manages MCP clients.");
        components.put("Client", "Lives inside the host and keeps one dedicated connection to one MCP server.");
        components.put("Server", "A program that exposes tools, resources and prompts to AI applications.");
        components.put("Transport", "The channel carrying JSON-RPC messages: STDIO (local process) or Streamable HTTP (remote).");
        result.put("components", components);

        Map<String, String> primitives = new LinkedHashMap<>();
        primitives.put("Tools", "Executable functions the model can call (for example add_numbers).");
        primitives.put("Resources", "Read-only data the application can load as context (files, records).");
        primitives.put("Prompts", "Reusable prompt templates offered by the server.");
        result.put("serverPrimitives", primitives);

        List<String> workflow = new ArrayList<>();
        workflow.add("1. Client sends 'initialize' and the server answers with its protocol version and capabilities");
        workflow.add("2. Client sends 'notifications/initialized' to finish the handshake");
        workflow.add("3. Client discovers capabilities with 'tools/list', 'resources/list' and 'prompts/list'");
        workflow.add("4. The host passes the discovered tools to the AI model");
        workflow.add("5. The model decides to use a tool and the client sends 'tools/call'");
        workflow.add("6. The server runs the tool and returns the result to the client");
        workflow.add("7. The host gives the result back to the model to produce the final answer");
        result.put("workflow", workflow);
        return result;
    }

    // ---------------------------------------------------------------
    // JSON-RPC handling (the mini MCP server)
    // ---------------------------------------------------------------

    @SuppressWarnings("unchecked")
    public Map<String, Object> handleRpc(Long serverId, Map<String, Object> request) {
        McpServer server = getServer(serverId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", request.get("id"));

        Object methodValue = request.get("method");
        String method = methodValue == null ? null : String.valueOf(methodValue);

        try {
            if (method == null || method.isBlank()) {
                throw new RpcException(-32600, "Invalid request: method is required");
            }
            Object paramsValue = request.get("params");
            Map<String, Object> params = paramsValue instanceof Map
                    ? (Map<String, Object>) paramsValue : new HashMap<String, Object>();
            response.put("result", dispatch(server, method, params));
        } catch (RpcException e) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("code", e.getCode());
            error.put("message", e.getMessage());
            response.put("error", error);
        }

        saveLog(serverId, method, request, response);
        return response;
    }

    private Object dispatch(McpServer server, String method, Map<String, Object> params) {
        switch (method) {
            case "initialize":
                return initialize(server);
            case "ping":
            case "notifications/initialized":
                return new LinkedHashMap<String, Object>();
            case "tools/list":
                return listTools(server.getId());
            case "tools/call":
                return callTool(server.getId(), params);
            case "resources/list":
                return listResources(server);
            case "resources/read":
                return readResource(server, params);
            case "prompts/list":
                return listPrompts(server.getId());
            default:
                throw new RpcException(-32601, "Method not found: " + method);
        }
    }

    private Map<String, Object> initialize(McpServer server) {
        Map<String, Object> capabilities = new LinkedHashMap<>();
        capabilities.put("tools", Map.of("listChanged", false));
        capabilities.put("resources", Map.of("subscribe", false, "listChanged", false));
        capabilities.put("prompts", Map.of("listChanged", false));

        Map<String, Object> serverInfo = new LinkedHashMap<>();
        serverInfo.put("name", server.getName());
        serverInfo.put("version", server.getVersion());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("protocolVersion", PROTOCOL_VERSION);
        result.put("capabilities", capabilities);
        result.put("serverInfo", serverInfo);
        return result;
    }

    private Map<String, Object> listTools(Long serverId) {
        List<Map<String, Object>> tools = new ArrayList<>();
        for (McpCapability capability : capabilityRepository.findByServerIdAndType(serverId, "TOOL")) {
            Map<String, Object> tool = new LinkedHashMap<>();
            tool.put("name", capability.getName());
            tool.put("description", capability.getDescription());
            tool.put("inputSchema", buildSchema(capability.getArguments()));
            tools.add(tool);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tools", tools);
        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callTool(Long serverId, Map<String, Object> params) {
        Object nameValue = params.get("name");
        if (nameValue == null) {
            throw new RpcException(-32602, "Invalid params: tool name is required");
        }
        String name = String.valueOf(nameValue);
        capabilityRepository.findFirstByServerIdAndTypeAndName(serverId, "TOOL", name)
                .orElseThrow(() -> new RpcException(-32602, "Unknown tool: " + name));

        Object argumentsValue = params.get("arguments");
        Map<String, Object> arguments = argumentsValue instanceof Map
                ? (Map<String, Object>) argumentsValue : new HashMap<String, Object>();

        boolean isError = false;
        String text;
        try {
            text = executeTool(name, arguments);
        } catch (IllegalArgumentException e) {
            isError = true;
            text = "Tool execution failed: " + e.getMessage();
        }

        Map<String, Object> content = new LinkedHashMap<>();
        content.put("type", "text");
        content.put("text", text);

        List<Map<String, Object>> contentList = new ArrayList<>();
        contentList.add(content);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", contentList);
        result.put("isError", isError);
        return result;
    }

    private Map<String, Object> listResources(McpServer server) {
        List<Map<String, Object>> resources = new ArrayList<>();
        for (McpCapability capability : capabilityRepository.findByServerIdAndType(server.getId(), "RESOURCE")) {
            Map<String, Object> resource = new LinkedHashMap<>();
            resource.put("uri", resourceUri(server, capability));
            resource.put("name", capability.getName());
            resource.put("description", capability.getDescription());
            resource.put("mimeType", "text/plain");
            resources.add(resource);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("resources", resources);
        return result;
    }

    private Map<String, Object> readResource(McpServer server, Map<String, Object> params) {
        Object uriValue = params.get("uri");
        if (uriValue == null) {
            throw new RpcException(-32602, "Invalid params: uri is required");
        }
        String uri = String.valueOf(uriValue);
        for (McpCapability capability : capabilityRepository.findByServerIdAndType(server.getId(), "RESOURCE")) {
            if (resourceUri(server, capability).equals(uri)) {
                Map<String, Object> content = new LinkedHashMap<>();
                content.put("uri", uri);
                content.put("mimeType", "text/plain");
                content.put("text", capability.getDescription());

                List<Map<String, Object>> contents = new ArrayList<>();
                contents.add(content);

                Map<String, Object> result = new LinkedHashMap<>();
                result.put("contents", contents);
                return result;
            }
        }
        throw new RpcException(-32002, "Resource not found: " + uri);
    }

    private Map<String, Object> listPrompts(Long serverId) {
        List<Map<String, Object>> prompts = new ArrayList<>();
        for (McpCapability capability : capabilityRepository.findByServerIdAndType(serverId, "PROMPT")) {
            Map<String, Object> prompt = new LinkedHashMap<>();
            prompt.put("name", capability.getName());
            prompt.put("description", capability.getDescription());
            prompts.add(prompt);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("prompts", prompts);
        return result;
    }

    private String resourceUri(McpServer server, McpCapability capability) {
        return "mcp://" + server.getName() + "/" + capability.getName();
    }

    // "a:number,b:number" becomes a JSON Schema object
    private Map<String, Object> buildSchema(String arguments) {
        Map<String, Object> properties = new LinkedHashMap<>();
        List<String> required = new ArrayList<>();
        if (arguments != null && !arguments.isBlank()) {
            for (String part : arguments.split(",")) {
                String[] pair = part.trim().split(":");
                String argName = pair[0].trim();
                if (argName.isEmpty()) {
                    continue;
                }
                String argType = pair.length > 1 ? pair[1].trim() : "string";
                Map<String, Object> property = new LinkedHashMap<>();
                property.put("type", argType);
                properties.put(argName, property);
                required.add(argName);
            }
        }
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("properties", properties);
        schema.put("required", required);
        return schema;
    }

    // The tools this sample server actually runs
    private String executeTool(String name, Map<String, Object> arguments) {
        switch (name) {
            case "add_numbers": {
                double a = toNumber(arguments.get("a"), "a");
                double b = toNumber(arguments.get("b"), "b");
                return format(a) + " + " + format(b) + " = " + format(a + b);
            }
            case "get_current_time":
                return "Current server time: " + LocalDateTime.now();
            default:
                return "Tool '" + name + "' executed with arguments " + arguments;
        }
    }

    private double toNumber(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Argument '" + field + "' is required");
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(String.valueOf(value));
    }

    private String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private void saveLog(Long serverId, String method, Map<String, Object> request, Map<String, Object> response) {
        McpMessageLog log = new McpMessageLog();
        log.setServerId(serverId);
        log.setMethod(method);
        log.setRequestJson(toJson(request));
        log.setResponseJson(toJson(response));
        log.setCreatedAt(LocalDateTime.now());
        logRepository.save(log);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }

    // ---------------------------------------------------------------
    // End-to-end workflow: initialize -> tools/list -> tools/call -> resources/list
    // ---------------------------------------------------------------

    @SuppressWarnings("unchecked")
    public Map<String, Object> runWorkflow(Long serverId, Map<String, Object> body) {
        McpServer server = getServer(serverId);

        String toolName = null;
        Map<String, Object> arguments = new HashMap<>();
        if (body != null) {
            if (body.get("toolName") != null) {
                toolName = String.valueOf(body.get("toolName"));
            }
            if (body.get("arguments") instanceof Map) {
                arguments = (Map<String, Object>) body.get("arguments");
            }
        }
        if (toolName == null || toolName.isBlank()) {
            List<McpCapability> tools = capabilityRepository.findByServerIdAndType(serverId, "TOOL");
            if (tools.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This server has no tools to call");
            }
            toolName = tools.get(0).getName();
        }

        List<Map<String, Object>> steps = new ArrayList<>();

        Map<String, Object> initParams = new LinkedHashMap<>();
        initParams.put("protocolVersion", PROTOCOL_VERSION);
        initParams.put("capabilities", new LinkedHashMap<String, Object>());
        Map<String, Object> clientInfo = new LinkedHashMap<>();
        clientInfo.put("name", "mcp-explorer-client");
        clientInfo.put("version", "1.0.0");
        initParams.put("clientInfo", clientInfo);
        steps.add(runStep(1, "Client opens the connection and performs the handshake",
                serverId, "initialize", initParams));

        steps.add(runStep(2, "Client discovers the tools offered by the server",
                serverId, "tools/list", new LinkedHashMap<String, Object>()));

        Map<String, Object> callParams = new LinkedHashMap<>();
        callParams.put("name", toolName);
        callParams.put("arguments", arguments);
        steps.add(runStep(3, "Model asks for a tool and the client calls it",
                serverId, "tools/call", callParams));

        steps.add(runStep(4, "Client discovers the resources offered by the server",
                serverId, "resources/list", new LinkedHashMap<String, Object>()));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("server", server.getName());
        result.put("transport", server.getTransport());
        result.put("steps", steps);
        return result;
    }

    private Map<String, Object> runStep(int step, String description, Long serverId,
                                        String method, Map<String, Object> params) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("jsonrpc", "2.0");
        request.put("id", step);
        request.put("method", method);
        request.put("params", params);

        Map<String, Object> response = handleRpc(serverId, request);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("step", step);
        result.put("description", description);
        result.put("request", request);
        result.put("response", response);
        return result;
    }

    // ---------------------------------------------------------------
    // Sample data
    // ---------------------------------------------------------------

    public void seedSampleData() {
        if (serverRepository.count() > 0) {
            return;
        }

        McpServer math = new McpServer();
        math.setName("math-time-server");
        math.setDescription("Local server that offers calculation and time tools");
        math.setTransport("STDIO");
        math.setVersion("1.0.0");
        math = serverRepository.save(math);
        addSeed(math.getId(), "TOOL", "add_numbers", "Adds two numbers", "a:number,b:number");
        addSeed(math.getId(), "TOOL", "get_current_time", "Returns the current server time", null);
        addSeed(math.getId(), "RESOURCE", "mcp-overview", "MCP lets AI applications connect to tools and data through one standard protocol.", null);
        addSeed(math.getId(), "PROMPT", "summarize_document", "Prompt template that summarizes a document", null);

        McpServer files = new McpServer();
        files.setName("file-server");
        files.setDescription("Remote server that exposes file access tools");
        files.setTransport("STREAMABLE_HTTP");
        files.setVersion("1.0.0");
        files = serverRepository.save(files);
        addSeed(files.getId(), "TOOL", "read_file", "Reads a file from the project folder", "path:string");
        addSeed(files.getId(), "RESOURCE", "project-readme", "Project readme file content", null);
    }

    private void addSeed(Long serverId, String type, String name, String description, String arguments) {
        McpCapability capability = new McpCapability();
        capability.setServerId(serverId);
        capability.setType(type);
        capability.setName(name);
        capability.setDescription(description);
        capability.setArguments(arguments);
        capabilityRepository.save(capability);
    }

    // JSON-RPC error carrier
    private static class RpcException extends RuntimeException {
        private final int code;

        RpcException(int code, String message) {
            super(message);
            this.code = code;
        }

        int getCode() {
            return code;
        }
    }
}
