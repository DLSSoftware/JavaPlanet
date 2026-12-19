# student-metrics-demo (20.3 Application Metrics)

Prerequisite: MySQL running locally. Update username/password in src/main/resources/application.properties.

Run:
    mvn spring-boot:run

## Student API (Postman) - base URL http://localhost:8080
Call these first so the metrics have data.

POST   /students          body: {"name":"Ravi Kumar","email":"ravi@mail.com","department":"CSE"}
GET    /students
GET    /students/1
DELETE /students/1

## Metrics URLs (open in the browser) - base URL http://localhost:8080/actuator

/actuator/metrics                                   list of all metric names

JVM metrics
/actuator/metrics/jvm.memory.used                   memory in use (bytes)
/actuator/metrics/jvm.memory.max                    maximum memory (bytes)
/actuator/metrics/jvm.threads.live                  live threads
/actuator/metrics/jvm.gc.pause                      garbage collection pauses
/actuator/metrics/jvm.classes.loaded                loaded classes

System / process metrics
/actuator/metrics/process.cpu.usage                 CPU used by this application (0 to 1)
/actuator/metrics/system.cpu.usage                  CPU used by the whole machine (0 to 1)
/actuator/metrics/process.uptime                    seconds since the application started
/actuator/metrics/disk.free                         free disk space (bytes)

Web and database metrics
/actuator/metrics/http.server.requests              request count and time
/actuator/metrics/http.server.requests?tag=uri:/students&tag=method:GET
/actuator/metrics/hikaricp.connections.active       active MySQL connections
/actuator/metrics/hikaricp.connections.max          maximum MySQL connections

Custom Student metrics
/actuator/metrics/student.created                   students created
/actuator/metrics/student.deleted                   students deleted
/actuator/metrics/student.count                     students currently in the database
/actuator/metrics/student.fetch.all                 count and time of GET /students

Prometheus format (all metrics as plain text)
/actuator/prometheus
