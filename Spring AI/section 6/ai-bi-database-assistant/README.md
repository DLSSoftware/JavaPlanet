# AI-Powered Business Intelligence & Database Assistant

Natural Language to SQL with Spring AI: schema injection and safe query execution.
Spring Boot 3.5 + Spring AI (OpenAI ChatClient) + MySQL 8.

1. Set `spring.datasource.password` in `application.properties`.
2. Set the key: `export OPENAI_API_KEY=sk-...` (Windows: `set OPENAI_API_KEY=sk-...`).
3. Run: `mvn clean spring-boot:run`  (tables and demo data are created from schema.sql and data.sql)
4. Open http://localhost:8080/

Endpoints: POST /api/ask, POST /api/ask/preview, GET /api/schema, POST /api/schema/refresh, GET /api/history
