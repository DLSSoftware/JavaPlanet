# Enterprise Multi-Agent Knowledge and Automation Platform (Spring AI + Spring Boot + MySQL)

Agents
- Router Agent      reads the request and picks the right specialist
- Knowledge Agent   answers policy / how-to questions from the knowledge base (tool: searchKnowledgeBase)
- Automation Agent  creates tickets, changes ticket status, lists open tickets
- Reporting Agent   reads ticket numbers and writes a short management report (read only)

Every agent run (request, agent, tools used, answer, latency, status) is saved in the table agent_run_log.

## Run
1. Install JDK 17, Maven 3.9+, MySQL 8.x.
2. Edit spring.datasource.password in src/main/resources/application.properties.
3. Set your key:
   - Windows (cmd): set OPENAI_API_KEY=sk-...
   - Linux/Mac:     export OPENAI_API_KEY=sk-...
4. mvn clean spring-boot:run

The database enterprise_agent_db is created automatically and four sample company documents are loaded on first start.

## Where to run what
- Browser: every GET url.
- Postman: every POST and PUT url (Body > raw > JSON).

## Agent endpoints
POST http://localhost:8080/api/agents/ask            (router chooses the agent)
     {"request": "How many leave days do I get every year?"}
     {"request": "Create an IT ticket: my laptop screen is flickering"}
     {"request": "Give me a ticket report"}

POST http://localhost:8080/api/agents/knowledge/ask   (talk to one agent directly)
POST http://localhost:8080/api/agents/automation/ask
POST http://localhost:8080/api/agents/report/ask
     {"request": "..."}

GET  http://localhost:8080/api/agents/runs            (audit log of the latest 20 runs)

## Knowledge base
POST http://localhost:8080/api/knowledge
     {"title": "Work From Home Policy", "category": "HR", "content": "Employees may work from home 2 days per week with manager approval."}
GET  http://localhost:8080/api/knowledge
GET  http://localhost:8080/api/knowledge/search?keyword=leave

## Tickets
POST http://localhost:8080/api/tickets
     {"title": "VPN not connecting", "description": "MFA prompt does not arrive", "department": "IT"}
GET  http://localhost:8080/api/tickets
GET  http://localhost:8080/api/tickets?status=OPEN
PUT  http://localhost:8080/api/tickets/1/status
     {"status": "RESOLVED"}
GET  http://localhost:8080/api/tickets/statistics

## Health
GET  http://localhost:8080/actuator/health
