# Intelligent Business Process Automation System (Spring AI Agentic Workflows)

Spring Boot 3.5.x + Spring AI 1.1.8 + Java 17 + MySQL 8.x + OpenAI (gpt-4o-mini).
Three workflow patterns built from the same AI call:
- SEQUENTIAL: extract details -> assess priority and risk -> draft action plan and reply (each step feeds the next)
- PARALLEL:   finance, legal and operations specialists run at the same time -> aggregator writes one report
- ROUTING:    a router classifies the request (BILLING / TECHNICAL / HR / SALES) -> the matching specialist handles it

Every run and every step (with its duration) is saved in MySQL.

## Run
1. Start MySQL 8.x (database `process_automation_db` is created automatically).
2. Set `spring.datasource.username` / `spring.datasource.password` in `application.properties`.
3. Set your OpenAI key before starting:
   - Windows (cmd):        set OPENAI_API_KEY=sk-...
   - Windows (PowerShell): $env:OPENAI_API_KEY="sk-..."
   - Linux / macOS:        export OPENAI_API_KEY=sk-...
4. `mvn spring-boot:run`  -> http://localhost:8080

To use another model provider, replace the `spring-ai-starter-model-openai` dependency in `pom.xml`
(for example `spring-ai-starter-model-ollama`) and change the properties. No Java changes are needed.

## Browser (GET) URLs
http://localhost:8080/api/workflows/runs
http://localhost:8080/api/workflows/runs/1     (final output + every step with its duration)

## Postman (POST) URLs  (Body > raw > JSON). Calls take 5 to 40 seconds.

POST http://localhost:8080/api/workflows/sequential
{ "request": "Hello, I am Rahul from Acme Traders. Invoice 4582 for 85000 INR was paid twice on 10 November. Please refund the extra payment before the month end audit." }

POST http://localhost:8080/api/workflows/parallel
{ "request": "We plan to sign a 2 year vendor contract worth 12 lakh INR with a cloud provider. Their data will be stored outside India and the migration needs 3 teams for 2 months." }

POST http://localhost:8080/api/workflows/routing
{ "request": "My laptop shows a blue screen every time I open the payroll software. It started after yesterday's update." }

POST http://localhost:8080/api/workflows/routing
{ "request": "I would like to know the price of your enterprise plan for 200 users and book a demo next week." }
