# Multi-Agent Research and Report Generation Platform (Spring AI)

Spring Boot 3.5.x + Spring AI 1.1.8 + Java 17 + MySQL 8.x + OpenAI (gpt-4o-mini).
A team of five agents is coordinated by an orchestrator to write a report on a topic:

  SUPERVISOR (outline) -> RESEARCHER (searches the knowledge base with a tool) -> ANALYST (insights and risks)
  -> WRITER (draft) -> REVIEWER (APPROVED / REVISE) -> WRITER revises -> REVIEWER ... (maximum 2 revisions)

The output of each agent is passed as the input of the next one. Every hand-off is saved in MySQL.
Agent roles and prompts are stored in MySQL and can be changed through the API.

## Run
1. Start MySQL 8.x (database `multi_agent_db` is created automatically).
2. Set `spring.datasource.username` / `spring.datasource.password` in `application.properties`.
3. Set your OpenAI key before starting:
   - Windows (cmd):        set OPENAI_API_KEY=sk-...
   - Windows (PowerShell): $env:OPENAI_API_KEY="sk-..."
   - Linux / macOS:        export OPENAI_API_KEY=sk-...
4. `mvn spring-boot:run`  -> http://localhost:8080

To use another model provider, replace the `spring-ai-starter-model-openai` dependency in `pom.xml`
(for example `spring-ai-starter-model-ollama`) and change the properties. No Java changes are needed.

The sample knowledge base covers three topics: Electric Vehicles, Renewable Energy and AI in Healthcare.
Reports on other topics need articles added first (see the knowledge POST below).

## Browser (GET) URLs
http://localhost:8080/api/platform/agents
http://localhost:8080/api/platform/knowledge
http://localhost:8080/api/platform/reports
http://localhost:8080/api/platform/reports/1   (final report + every agent hand-off in order)

## Postman URLs  (Body > raw > JSON). Generating a report takes 30 to 120 seconds.

POST http://localhost:8080/api/platform/reports
{ "topic": "Electric Vehicles" }

POST http://localhost:8080/api/platform/reports
{ "topic": "Challenges of renewable energy adoption" }

POST http://localhost:8080/api/platform/reports
{ "topic": "Risks and benefits of AI in healthcare" }

Add knowledge for a new topic:
POST http://localhost:8080/api/platform/knowledge
{ "topic": "Remote Work", "title": "Remote Work Productivity",
  "content": "Remote work can reduce commuting time and widen the hiring pool. Teams need clear communication practices and regular check-ins to stay aligned." }

Change an agent's prompt:
PUT http://localhost:8080/api/platform/agents/WRITER
{ "systemPrompt": "You are a professional report writer. Write a concise report of at most 400 words with a title, an introduction, one section for each part of the outline and a conclusion. Use only the research notes and the analysis you are given. When you receive reviewer feedback, revise the draft and return the full report." }
