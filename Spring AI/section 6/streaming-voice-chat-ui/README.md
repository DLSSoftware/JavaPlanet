# ChatGPT-Style Streaming & Voice Web Interface

React (Vite) + Spring Boot 3.5 + Spring AI. Replies stream token by token with Server-Sent Events (SSE);
voice input and spoken replies use the browser Web Speech API.

## Run
1. Backend: `cd backend`, set the key (`export OPENAI_API_KEY=sk-...` or `set OPENAI_API_KEY=sk-...` on Windows), then `mvn clean spring-boot:run` (port 8080).
2. Frontend: `cd frontend`, `npm install`, `npm run dev`, open http://localhost:5173 (Chrome or Edge recommended for voice).

## API
POST /api/chat/stream  body: {"messages":[{"role":"user","content":"Hello"}]}  -> text/event-stream
Events: `token` {"t":"..."}, `done` {"done":"true"}, `error` {"message":"..."}
