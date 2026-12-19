# AI Observability Dashboard (Spring AI + Spring Boot + MySQL)

## Run
1. Install JDK 17, Maven 3.9+, MySQL 8.x.
2. Edit spring.datasource.password in src/main/resources/application.properties.
3. Set your key:
   - Windows (cmd): set OPENAI_API_KEY=sk-...
   - Linux/Mac: export OPENAI_API_KEY=sk-...
4. mvn clean spring-boot:run
5. Open http://localhost:8080/ (dashboard page)

The database ai_observability_db is created automatically.
Without a real key the app still starts; every AI call is stored as FAILED.

## Where to run what
- Browser: every GET url below.
- Postman: the POST url.

## Endpoints
POST http://localhost:8080/api/ai/chat
Content-Type: application/json

    {"prompt": "Explain Spring Boot in two sentences"}

GET http://localhost:8080/api/dashboard/summary
GET http://localhost:8080/api/dashboard/recent
GET http://localhost:8080/api/dashboard/slowest
GET http://localhost:8080/api/dashboard/failures
GET http://localhost:8080/api/dashboard/models
GET http://localhost:8080/api/dashboard/metrics

## Actuator / Micrometer
GET http://localhost:8080/actuator/health
GET http://localhost:8080/actuator/metrics
GET http://localhost:8080/actuator/metrics/gen_ai.client.token.usage
GET http://localhost:8080/actuator/metrics/gen_ai.client.token.usage?tag=gen_ai.token.type:input
GET http://localhost:8080/actuator/metrics/gen_ai.client.operation
GET http://localhost:8080/actuator/prometheus

(The gen_ai metrics appear only after at least one successful AI call.)
