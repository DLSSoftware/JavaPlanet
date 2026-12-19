# Student YAML Demo (Spring Boot 3 + MySQL)

## Requirements
- JDK 17 or newer, Maven 3.6+, MySQL 8 running on localhost:3306

## Configure
Defaults: user `root`, password `root`. Override without editing files:
  Windows (cmd):   set DB_PASSWORD=yourpassword
  Linux/Mac:       export DB_PASSWORD=yourpassword
Databases `studentdb_dev` / `studentdb_prod` and table `students` are created automatically.

## Run
  mvn spring-boot:run                                   (dev  -> http://localhost:8081/api)
  mvn spring-boot:run -Dspring-boot.run.profiles=prod   (prod -> http://localhost:9090/api)

## Endpoints (dev)
GET    http://localhost:8081/api/config
GET    http://localhost:8081/api/service-name
POST   http://localhost:8081/api/students
GET    http://localhost:8081/api/students
GET    http://localhost:8081/api/students/1
PUT    http://localhost:8081/api/students/1
DELETE http://localhost:8081/api/students/1
