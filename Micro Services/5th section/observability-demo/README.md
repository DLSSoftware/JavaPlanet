# Microservices Observability Dashboard

Two Spring Boot 3.3.x services (Java 17):
- observability-dashboard  (port 8080, MySQL database `observabilitydb`)
- inventory-service        (port 8081, no database)

## Start order
1. Zipkin:   docker run -d -p 9411:9411 openzipkin/zipkin      -> http://localhost:9411
2. MySQL running locally; edit username/password in observability-dashboard/src/main/resources/application.properties
3. cd inventory-service && mvn spring-boot:run
4. cd observability-dashboard && mvn spring-boot:run
(The apps still run without Zipkin; they only log a warning when exporting traces.)

## Dashboard APIs (Postman)
| Method | URL | Body |
|---|---|---|
| POST | http://localhost:8080/api/dashboard/services | {"name":"inventory-service","url":"http://localhost:8081"} |
| POST | http://localhost:8080/api/dashboard/services | {"name":"payment-service","url":"http://localhost:8099"} |
| GET | http://localhost:8080/api/dashboard/services | - |
| POST | http://localhost:8080/api/dashboard/check | - |
| GET | http://localhost:8080/api/dashboard/summary | - |
| GET | http://localhost:8080/api/dashboard/trace-demo/laptop | - |
| DELETE | http://localhost:8080/api/dashboard/services/1 | - |

## Monitoring URLs (browser)
- http://localhost:8080/actuator/health            (includes custom "monitoredServices" check)
- http://localhost:8080/actuator/metrics/dashboard.health.checks
- http://localhost:8080/actuator/prometheus
- http://localhost:8081/actuator/health
- http://localhost:9411                            (Zipkin: search service dashboard-service)
