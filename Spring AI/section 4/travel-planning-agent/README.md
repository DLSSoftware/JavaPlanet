# AI-Powered Personal Travel Planning Agent (Spring AI)

Spring Boot 3.5.x + Spring AI 1.1.8 + Java 17 + MySQL 8.x + OpenAI (gpt-4o-mini).
The AI model plans the trip, decides which tools to call (destination info, flights, hotels, budget calculator),
reasons over the results and writes the final itinerary. Every tool execution is saved as an agent step.

## Run
1. Start MySQL 8.x (database `travel_agent_db` is created automatically).
2. Set `spring.datasource.username` / `spring.datasource.password` in `application.properties`.
3. Set your OpenAI key in an environment variable before starting:
   - Windows (cmd):   set OPENAI_API_KEY=sk-...
   - Windows (PowerShell): $env:OPENAI_API_KEY="sk-..."
   - Linux / macOS:   export OPENAI_API_KEY=sk-...
4. `mvn spring-boot:run`  -> http://localhost:8080

To use another model provider, replace the `spring-ai-starter-model-openai` dependency in `pom.xml`
(for example `spring-ai-starter-model-ollama` or `spring-ai-starter-model-anthropic`) and change the properties.
No Java code changes are needed.

Sample data (4 destinations, 5 flights from Hyderabad, 8 hotels, prices in INR) is loaded on first start.
The agent can only plan trips from Hyderabad to Goa, Dubai, Bangkok and Paris, because it only uses data from its tools.

## Browser (GET) URLs
http://localhost:8080/api/agent/destinations
http://localhost:8080/api/agent/flights
http://localhost:8080/api/agent/hotels
http://localhost:8080/api/agent/plans
http://localhost:8080/api/agent/plans/1        (final answer + every tool step the agent executed)

## Postman (POST) URL  (Body > raw > JSON)
POST http://localhost:8080/api/agent/plan
(The call can take 10 to 40 seconds because the model makes several tool calls.)

{ "request": "Plan a 4-night trip from Hyderabad to Goa in December for 2 people. Total budget 60000 INR. We like beaches and local food." }

{ "request": "I want a 5-night holiday from Hyderabad to Dubai. Budget is 90000 INR for one person. Find the best flight and hotel." }

{ "request": "Compare Bangkok and Goa for a 3-night trip from Hyderabad under 40000 INR and tell me which is better." }
