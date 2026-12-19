# Cloud-Ready AI Microservices Platform (Spring AI + Docker + Kubernetes + MySQL)

Services
- ai-chat-service     port 8081  database ai_chat_db     (answers questions with Spring AI)
- ai-summary-service  port 8082  database ai_summary_db  (summarizes text with Spring AI)
- MySQL 8             one MySQL server, one database per service

Needs: JDK 17 + Maven (only to run from IDE), Docker Desktop, an OpenAI API key.
Kubernetes: Docker Desktop (enable Kubernetes) or Minikube, plus kubectl.

--------------------------------------------------------------------
A. Run with Docker Compose
--------------------------------------------------------------------
  Windows (cmd):   set OPENAI_API_KEY=sk-...
  Linux / Mac:     export OPENAI_API_KEY=sk-...

  docker compose up --build
  docker compose down            (stop; add -v to also delete the MySQL data)

Without a real key the services still start, but AI calls return 502.

--------------------------------------------------------------------
B. Deploy to Kubernetes
--------------------------------------------------------------------
1. Build the images (from this folder):
     docker build -t ai-chat-service:1.0 ./ai-chat-service
     docker build -t ai-summary-service:1.0 ./ai-summary-service

   Minikube only: load the images into the cluster
     minikube image load ai-chat-service:1.0
     minikube image load ai-summary-service:1.0

2. Create the namespace and the secret (the key never goes into a file):
     kubectl apply -f k8s/00-namespace.yaml
     kubectl -n ai-platform create secret generic ai-secrets \
        --from-literal=DB_PASSWORD=root \
        --from-literal=OPENAI_API_KEY=sk-your-key

3. Deploy everything:
     kubectl apply -f k8s/

4. Check:
     kubectl -n ai-platform get pods
     kubectl -n ai-platform get svc
     kubectl -n ai-platform logs deploy/ai-chat-service

5. Reach the services (use port-forward; it works on every cluster):
     kubectl -n ai-platform port-forward svc/ai-chat-service 8081:8081
     kubectl -n ai-platform port-forward svc/ai-summary-service 8082:8082
   (Docker Desktop Kubernetes also exposes NodePorts 30081 and 30082 on localhost.)

6. Scale / autoscale:
     kubectl -n ai-platform scale deploy/ai-chat-service --replicas=3
     kubectl -n ai-platform get hpa        (HPA needs metrics-server)

7. Remove everything:
     kubectl delete namespace ai-platform

--------------------------------------------------------------------
Endpoints (Postman for POST, browser for GET)
--------------------------------------------------------------------
POST http://localhost:8081/api/chat
     {"question": "What is Kubernetes in two sentences?"}
GET  http://localhost:8081/api/chat/history
GET  http://localhost:8081/api/chat/info          (shows which pod answered)

POST http://localhost:8082/api/summary
     {"text": "Docker packages an application with everything it needs into a container. Kubernetes runs many containers across machines, restarts failed ones, and scales them up or down."}
GET  http://localhost:8082/api/summary/history
GET  http://localhost:8082/api/summary/info

Health and metrics
GET  http://localhost:8081/actuator/health
GET  http://localhost:8081/actuator/health/liveness
GET  http://localhost:8081/actuator/health/readiness
GET  http://localhost:8081/actuator/prometheus
(same paths on port 8082)
