# AI-Powered Knowledge Management System (Spring AI + PGVector, Redis, MongoDB)

## 1. Start the vector databases
    docker compose up -d
MySQL runs locally (edit username/password in application.properties).

## 2. Run
    mvn spring-boot:run
First start downloads the embedding model (all-MiniLM-L6-v2, ~90 MB). No API key is needed.

## 3. Endpoints (Postman, base URL http://localhost:8080)
| Method | URL | Purpose |
|---|---|---|
| POST | /api/knowledge/articles?store=pgvector | Save article + index in PGVector |
| POST | /api/knowledge/articles?store=redis | Save article + index in Redis |
| POST | /api/knowledge/articles?store=mongodb | Save article + index in MongoDB |
| POST | /api/knowledge/articles/{id}/index?store=redis | Index an existing article in another store |
| GET  | /api/knowledge/articles | List articles (MySQL) |
| GET  | /api/knowledge/search?store=pgvector&query=...&topK=3 | Semantic search |
| DELETE | /api/knowledge/articles/{id} | Remove from MySQL and every store |

## 4. POST payloads
```json
{ "title": "Employee Leave Policy", "content": "Employees get 24 paid leave days per year. Leave requests must be approved by the reporting manager at least two days in advance.", "category": "HR", "author": "Anita" }
```
```json
{ "title": "VPN Setup Guide", "content": "To work remotely and securely, install the corporate VPN client, sign in with your company email and enable multi-factor authentication.", "category": "IT", "author": "Ravi" }
```
```json
{ "title": "Kubernetes Deployment Guide", "content": "Deploy services to the cluster using Helm charts. Always run kubectl rollout status to confirm the new pods are healthy.", "category": "DevOps", "author": "Meera" }
```
Search example: GET /api/knowledge/search?store=pgvector&query=how can I connect to office network from home&topK=2

## Notes
- MongoDB Atlas vector search needs the Atlas image (docker-compose provides it). The vector index takes a few seconds to become READY - retry the first search if it is empty.
- Redis needs the redis-stack image (RediSearch module); plain redis will not work.
