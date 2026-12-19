# Automated University Management System Deployment

Spring Boot 3.3.x | Java 17 | MySQL 8 | Docker | Kubernetes | GitHub Actions

Services: student-service (8081, studentdb), course-service (8082, coursedb), mysql (one pod, PVC)

## A. Deploy on a local cluster (Minikube / Docker Desktop Kubernetes)
1. Build the images where the cluster can see them:
   - Minikube:   eval $(minikube docker-env)        (Windows PowerShell: & minikube -p minikube docker-env --shell powershell | Invoke-Expression)
   - Docker Desktop Kubernetes: nothing extra
2. docker build -t university/student-service:latest ./student-service
   docker build -t university/course-service:latest  ./course-service
3. kubectl apply -f k8s/
4. kubectl get pods -n university -w        (wait until all pods are 1/1 Running)
5. Port-forward (one terminal each):
   kubectl port-forward svc/student-service 8081:8081 -n university
   kubectl port-forward svc/course-service  8082:8082 -n university

## Useful kubectl commands
    kubectl get all -n university
    kubectl logs deployment/student-service -n university
    kubectl describe pod <pod-name> -n university
    kubectl scale deployment student-service --replicas=2 -n university
    kubectl rollout restart deployment/student-service -n university
    kubectl rollout undo deployment/student-service -n university
    kubectl delete namespace university          (removes everything, including the database volume)

## APIs (Postman)
| Method | URL | Body |
|---|---|---|
| POST | http://localhost:8081/api/students | {"name":"Ravi Kumar","email":"ravi@uni.edu","department":"CSE"} |
| POST | http://localhost:8081/api/students | {"name":"Sita Devi","email":"sita@uni.edu","department":"ECE"} |
| GET | http://localhost:8081/api/students | - |
| GET | http://localhost:8081/api/students?department=CSE | - |
| GET | http://localhost:8081/api/students/1 | - |
| PUT | http://localhost:8081/api/students/1 | {"name":"Ravi Kumar","email":"ravi.kumar@uni.edu","department":"CSE"} |
| DELETE | http://localhost:8081/api/students/2 | - |
| POST | http://localhost:8082/api/courses | {"title":"Data Structures","department":"CSE","credits":4} |
| GET | http://localhost:8082/api/courses | - |
| GET | http://localhost:8082/api/courses/1 | - |
| PUT | http://localhost:8082/api/courses/1 | {"title":"Data Structures and Algorithms","department":"CSE","credits":4} |
| DELETE | http://localhost:8082/api/courses/1 | - |
Health: http://localhost:8081/actuator/health and http://localhost:8082/actuator/health

## B. CI/CD with GitHub Actions (.github/workflows/ci-cd.yml)
Push this folder to a GitHub repository (branch main), then add these repository secrets:
- DOCKERHUB_USERNAME  - your Docker Hub user name
- DOCKERHUB_TOKEN     - a Docker Hub access token
- KUBE_CONFIG         - your kubeconfig, base64 encoded (Linux/macOS: base64 -w0 ~/.kube/config)
The cluster must be reachable from GitHub (a cloud cluster such as EKS/AKS/GKE; a local Minikube is not).
Every push to main then runs: build + unit tests -> Docker images pushed -> kubectl apply + rollout.
Pull requests run only the build and tests.

## Run a service without Kubernetes
Start local MySQL, then: cd student-service && mvn spring-boot:run   (defaults in application.properties)
