# student-actuator-demo (20.1 Spring Boot Actuator)

Prerequisite: MySQL running locally. Update username/password in src/main/resources/application.properties.

Run:
    mvn spring-boot:run

## Student API (Postman) - base URL http://localhost:8080

POST   /students          body: {"name":"Ravi Kumar","email":"ravi@mail.com","department":"CSE"}
GET    /students
GET    /students/1
PUT    /students/1        body: {"name":"Ravi Reddy","email":"ravi@mail.com","department":"IT"}
DELETE /students/1

## Actuator endpoints (open in the browser) - base URL http://localhost:8080/actuator

/actuator                                  list of all exposed endpoints
/actuator/health                           application + database status
/actuator/info                             application information (info.* properties)
/actuator/metrics                          list of metric names
/actuator/metrics/jvm.memory.used          JVM memory in use
/actuator/metrics/http.server.requests     request count and timing (call the Student API first)
/actuator/env                              environment and configuration properties
/actuator/beans                            all Spring beans
/actuator/mappings                         all URL mappings
/actuator/loggers                          logger names and levels
/actuator/configprops                      @ConfigurationProperties values
/actuator/conditions                       auto-configuration conditions report
/actuator/threaddump                       current threads

NOTE: env shows real values (including the database password) - for learning only.
In production expose only health and info.
