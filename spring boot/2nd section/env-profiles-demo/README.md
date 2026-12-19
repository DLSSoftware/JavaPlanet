# student-profiles-demo

Requires Java 17, Maven, MySQL (root / root, or edit application.properties).

Run with the default profile (dev, port 8080):
    mvn spring-boot:run

Run with another profile:
    mvn spring-boot:run -Dspring-boot.run.profiles=test    (port 8081, student_test_db)
    mvn spring-boot:run -Dspring-boot.run.profiles=prod    (port 9090, student_prod_db)

Or with the jar:
    mvn clean package
    java -jar target/student-profiles-demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod

URLs:
    GET  /api/env/info
    POST /api/students
    GET  /api/students
