# student-health-demo (20.2 Health Monitoring)

Prerequisite: MySQL running locally. Update username/password in src/main/resources/application.properties.

Run:
    mvn spring-boot:run

## Health URLs (open in the browser) - base URL http://localhost:8080/actuator

/actuator/health                     overall status + db, diskSpace, ping, student
/actuator/health/db                  only the MySQL connection
/actuator/health/diskSpace           only disk space
/actuator/health/student             only the custom Student indicator
/actuator/health/database            custom group (db + student)
/actuator/health/liveness            is the application alive?
/actuator/health/readiness           is the application ready for traffic?

## Student API (Postman) - base URL http://localhost:8080

POST   /students          body: {"name":"Ravi Kumar","email":"ravi@mail.com","department":"CSE"}
GET    /students
GET    /students/1
DELETE /students/1

## Experiment: simulate a database failure
1. Open /actuator/health -> status UP (HTTP 200)
2. Stop MySQL
3. Refresh /actuator/health -> status DOWN (HTTP 503); db and student show the error
4. Start MySQL again, refresh -> UP
