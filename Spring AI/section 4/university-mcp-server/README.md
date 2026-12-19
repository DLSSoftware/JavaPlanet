# University Management MCP Server (Spring AI)

Spring Boot 3.5.x + Spring AI 1.1.8 + Java 17 + MySQL 8.x.
The methods of `UniversityService` marked with `@Tool` are published as MCP tools.

## Run
1. Start MySQL 8.x (database `university_mcp_db` is created automatically).
2. Set `spring.datasource.username` / `spring.datasource.password` in `application.properties`.
3. `mvn spring-boot:run`  -> http://localhost:8080
4. MCP endpoint (Streamable HTTP): http://localhost:8080/mcp

Sample data (3 students, 3 courses, 2 enrollments) is loaded on first start.

## 1. REST URLs (browser / Postman)
GET  http://localhost:8080/api/university/summary
GET  http://localhost:8080/api/university/students
GET  http://localhost:8080/api/university/students?department=Computer Science
GET  http://localhost:8080/api/university/students/1
GET  http://localhost:8080/api/university/students/1/enrollments
GET  http://localhost:8080/api/university/courses
GET  http://localhost:8080/api/university/courses?department=Mechanical

POST http://localhost:8080/api/university/students
{ "name": "Priya Reddy", "email": "priya.reddy@university.edu", "department": "Electronics", "yearOfStudy": 2 }

POST http://localhost:8080/api/university/courses
{ "code": "EC101", "title": "Basic Electronics", "department": "Electronics", "credits": 3 }

POST http://localhost:8080/api/university/enrollments
{ "studentId": 1, "courseCode": "ME101" }

## 2. Test the MCP server with MCP Inspector (recommended)
npx @modelcontextprotocol/inspector
Transport Type: Streamable HTTP, URL: http://localhost:8080/mcp -> Connect -> Tools -> List Tools -> run a tool.

## 3. Test the MCP server with Postman (raw JSON-RPC)
POST http://localhost:8080/mcp
Headers: Content-Type: application/json
         Accept: application/json, text/event-stream

Step A - initialize:
{ "jsonrpc": "2.0", "id": 1, "method": "initialize",
  "params": { "protocolVersion": "2025-06-18", "capabilities": {},
              "clientInfo": { "name": "postman", "version": "1.0.0" } } }
Copy the value of the response header  Mcp-Session-Id  and add it as a request header
(Mcp-Session-Id: <value>) to every request below.

Step B - initialized notification:
{ "jsonrpc": "2.0", "method": "notifications/initialized" }

Step C - list tools:
{ "jsonrpc": "2.0", "id": 2, "method": "tools/list" }

Step D - call a tool:
{ "jsonrpc": "2.0", "id": 3, "method": "tools/call",
  "params": { "name": "get_student", "arguments": { "studentId": 1 } } }

{ "jsonrpc": "2.0", "id": 4, "method": "tools/call",
  "params": { "name": "enroll_student", "arguments": { "studentId": 2, "courseCode": "CS101" } } }

{ "jsonrpc": "2.0", "id": 5, "method": "tools/call",
  "params": { "name": "search_students", "arguments": { "department": "Computer Science" } } }

## 4. Connect an AI client (Claude Desktop / any MCP client)
Add a remote MCP server with URL http://localhost:8080/mcp (Streamable HTTP).
