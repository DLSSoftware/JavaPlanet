# AI Prompt Engineering Playground (Spring AI + MySQL)

## Setup
1. MySQL: CREATE DATABASE prompt_playground;
2. Update username/password in src/main/resources/application.properties
3. Set your key:  export OPENAI_API_KEY=sk-...   (Windows: setx OPENAI_API_KEY "sk-...")
4. Run: mvn spring-boot:run   (port 8080)

## Endpoints (Postman)
POST http://localhost:8080/api/playground/chat/user
  {"userPrompt": "Explain REST API in 3 lines"}

POST http://localhost:8080/api/playground/chat/system-user
  {"systemPrompt": "You are a pirate. Reply in pirate style.",
   "userPrompt": "Explain what a database index is"}

POST http://localhost:8080/api/playground/templates
  {"name": "summarize", "description": "Summarizes text",
   "systemText": "You are a {role}. Be {tone}.",
   "userText": "Summarize this in {lines} lines: {text}"}

POST http://localhost:8080/api/playground/chat/template/explain-topic
  {"variables": {"tone": "funny", "topic": "Spring Beans", "audience": "beginner"}}

POST http://localhost:8080/api/playground/chat/template/summarize
  {"variables": {"role": "news editor", "tone": "neutral", "lines": "2", "text": "Spring AI provides a ChatClient API..."}}

GET  http://localhost:8080/api/playground/templates
GET  http://localhost:8080/api/playground/history

Note: {curly} placeholders are template variables. Avoid raw { } (e.g. JSON) inside templates.
