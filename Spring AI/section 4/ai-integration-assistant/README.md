# Multi-Service AI Integration Assistant (Spring AI MCP Client)

Spring Boot 3.5.x + Spring AI 1.1.8 + Java 17 + MySQL 8.x.
This application is an MCP client. It connects to external MCP servers, discovers their tools and calls them.

## Run (order matters)
1. Start MySQL 8.x (database `ai_assistant_db` is created automatically).
2. Start the MCP server first: the University MCP server from the previous topic (http://localhost:8080/mcp).
   The client connects to it while this application starts.
3. Set `spring.datasource.username` / `spring.datasource.password` in `application.properties`.
4. `mvn spring-boot:run`  -> http://localhost:8081

## Add one more service
Add another named connection in `application.properties`
(spring.ai.mcp.client.streamable-http.connections.<name>.url / .endpoint) and start that MCP server too.
The assistant searches every connected server for the requested tool.

## Browser (GET) URLs
http://localhost:8081/api/assistant/servers
http://localhost:8081/api/assistant/tools
http://localhost:8081/api/assistant/students/1/overview
http://localhost:8081/api/assistant/history

## Postman (POST) URL  (Body > raw > JSON)
POST http://localhost:8081/api/assistant/tools/call

Search students:
{ "toolName": "search_students", "arguments": { "department": "Computer Science" } }

Get one student (serverName is optional, it narrows the search to one server):
{ "serverName": "university-mcp-server", "toolName": "get_student", "arguments": { "studentId": 1 } }

Enroll a student:
{ "toolName": "enroll_student", "arguments": { "studentId": 2, "courseCode": "CS101" } }

Add a course:
{ "toolName": "add_course",
  "arguments": { "code": "EC101", "title": "Basic Electronics", "department": "Electronics", "credits": 3 } }

University summary (no arguments):
{ "toolName": "get_university_summary" }
