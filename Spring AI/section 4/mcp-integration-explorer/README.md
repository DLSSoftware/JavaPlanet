# MCP-Based AI Integration Explorer

Spring Boot 3.3.x + Java 17 + MySQL 8.x. A small MCP-style server that shows the MCP architecture
(host, client, server, transport), its primitives (tools, resources, prompts) and the JSON-RPC workflow.

## Run
1. Start MySQL 8.x (database `mcp_explorer_db` is created automatically).
2. Set `spring.datasource.username` and `spring.datasource.password` in `src/main/resources/application.properties`.
3. `mvn spring-boot:run`  (app runs on http://localhost:8080)

Two sample servers are loaded on first start: id 1 = math-time-server, id 2 = file-server.

## Browser (GET) URLs
- http://localhost:8080/api/mcp/architecture
- http://localhost:8080/api/mcp/servers
- http://localhost:8080/api/mcp/servers/1
- http://localhost:8080/api/mcp/servers/1/capabilities
- http://localhost:8080/api/mcp/servers/1/capabilities?type=TOOL
- http://localhost:8080/api/mcp/servers/1/logs

## Postman (POST) URLs  (Body > raw > JSON)

### 1. Register a server
POST http://localhost:8080/api/mcp/servers
{
  "name": "weather-server",
  "description": "Server that offers weather tools",
  "transport": "STREAMABLE_HTTP",
  "version": "1.0.0"
}

### 2. Add a capability (type = TOOL, RESOURCE or PROMPT)
POST http://localhost:8080/api/mcp/servers/3/capabilities
{
  "type": "TOOL",
  "name": "get_weather",
  "description": "Returns the weather of a city",
  "arguments": "city:string"
}

### 3. Raw MCP JSON-RPC calls
POST http://localhost:8080/api/mcp/servers/1/rpc

initialize:
{ "jsonrpc": "2.0", "id": 1, "method": "initialize",
  "params": { "protocolVersion": "2025-06-18", "capabilities": {},
              "clientInfo": { "name": "postman", "version": "1.0.0" } } }

tools/list:
{ "jsonrpc": "2.0", "id": 2, "method": "tools/list" }

tools/call:
{ "jsonrpc": "2.0", "id": 3, "method": "tools/call",
  "params": { "name": "add_numbers", "arguments": { "a": 10, "b": 25 } } }

resources/list:
{ "jsonrpc": "2.0", "id": 4, "method": "resources/list" }

resources/read:
{ "jsonrpc": "2.0", "id": 5, "method": "resources/read",
  "params": { "uri": "mcp://math-time-server/mcp-overview" } }

prompts/list:
{ "jsonrpc": "2.0", "id": 6, "method": "prompts/list" }

### 4. Run the complete workflow in one call
POST http://localhost:8080/api/mcp/servers/1/workflow
{
  "toolName": "add_numbers",
  "arguments": { "a": 10, "b": 25 }
}
(Body is optional: with no body the first tool of the server is called.)
