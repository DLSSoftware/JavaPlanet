# Automated AI Quality Evaluation System
Spring Boot 3.5.0 + Spring AI 1.0.0 + Spring Data JPA + MySQL

## Run
1. Start MySQL 8.x (database `ai_evaluation_db` is created automatically). Edit username/password in `application.properties` if needed.
2. Set your key:  Windows `set OPENAI_API_KEY=sk-...`  |  Linux/Mac `export OPENAI_API_KEY=sk-...`
3. `mvn spring-boot:run`  (server: http://localhost:8080). No login is required.
4. Unit tests (no AI call, no database): `mvn test`

## What is evaluated
| Type  | System under test | Checks |
|-------|-------------------|--------|
| LLM   | Plain chat model | keyword score + AI judge correctness |
| RAG   | Answers from documents in MySQL | expected document retrieved + keyword score + judge correctness + faithfulness |
| AGENT | Order support agent with 2 tools (getOrderStatus, checkRefundEligibility) | expected tool called + judge correctness |

A run compares its pass rate with the previous run of the same scope: BASELINE (first run), STABLE, or REGRESSION (drop of more than `evaluation.regression-tolerance` points).

## Endpoints
| Method | URL | Body |
|--------|-----|------|
| POST | /api/system/llm | {"question":"What is the capital of France?"} |
| POST | /api/system/rag | {"question":"How much does express shipping cost?"} |
| POST | /api/system/agent | {"question":"Where is my order ORD-1001?"} |
| POST | /api/evaluations/run?type=ALL | - (type = ALL, LLM, RAG or AGENT) |
| GET  | /api/evaluations | - |
| GET  | /api/evaluations/{id} | - |
| GET  | /api/evaluations/{id}/results | - |
| GET  | /api/evaluations/{id}/failures | - |
| GET  | /api/test-cases | - |
| POST | /api/test-cases | {"name":"Currency","type":"LLM","question":"What currency does Japan use?","expectedAnswer":"Japan uses the yen.","expectedKeywords":"yen"} |
| DELETE | /api/test-cases/{id} | - |
| GET  | /api/documents | - |
| POST | /api/documents | {"title":"Return Packaging","content":"Items must be returned in original packaging."} |
| DELETE | /api/documents/{id} | - |
| GET  | /api/orders | - |
| POST | /api/orders | {"orderId":"ORD-1004","status":"DELIVERED","amount":899.0,"deliveredDaysAgo":5} |

## Try this
1. Run ALL once (BASELINE), then open /results and /failures.
2. Delete the "Refund Policy" document, run RAG again: the refund test fails (retrieval miss) and the run shows REGRESSION.
3. Add the document back, run again: STABLE.
