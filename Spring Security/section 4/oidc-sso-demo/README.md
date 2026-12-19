# OIDC with Spring Security - University Single Sign-On Portal

Two Spring Boot 3.3.5 projects (Java 17 or newer, Maven, MySQL 8.x). No Lombok is used.

| Project | Role | Port |
|---|---|---|
| sso-server | OIDC Identity Provider (Spring Authorization Server, users in MySQL) | 9000 |
| university-app | OIDC client. One project, run 3 times with the profiles student, library, faculty | 8081 / 8082 / 8083 |

## Run (Maven)
1. Start MySQL (user root / password root. Change them in sso-server/src/main/resources/application.properties if different).
2. Terminal 1:  cd sso-server      && mvn spring-boot:run
3. Terminal 2:  cd university-app  && mvn spring-boot:run -Dspring-boot.run.profiles=student
4. Terminal 3:  cd university-app  && mvn spring-boot:run -Dspring-boot.run.profiles=library
5. Terminal 4:  cd university-app  && mvn spring-boot:run -Dspring-boot.run.profiles=faculty

## Run (IntelliJ IDEA)
1. Open the folder oidc-sso-demo, then File > Open > sso-server/pom.xml (Open as Project), and add university-app/pom.xml with Maven tool window > "+" (Add Maven Projects).
2. Run SsoServerApplication.
3. Run UniversityAppApplication. It starts as the Student Portal by default (spring.profiles.active=student).
4. For Library and Faculty: Run > Edit Configurations > Copy the UniversityAppApplication configuration,
   set "Active profiles" to library (or faculty), tick "Allow multiple instances", and run it.
   (Active profiles field: Modify options > Add VM options... or the "Active profiles" box.)

## Sample users (created on first start)
| Username | Password | Role | Student Portal | Library App | Faculty Portal |
|---|---|---|---|---|---|
| student1 | student123 | STUDENT | allowed | allowed | 403 |
| faculty1 | faculty123 | FACULTY | 403 | allowed | allowed |
| admin1   | admin123   | ADMIN   | allowed | allowed | allowed |

## Test the single sign-on (use a browser)
1. http://localhost:8081  -> redirected to the SSO login page (port 9000) -> sign in as student1 -> Student Portal JSON
2. http://localhost:8082  -> Library App opens WITHOUT asking for the password (this is SSO)
3. http://localhost:8083  -> student1 is signed in automatically but gets 403 (role not allowed)
4. http://localhost:8081/claims -> the OIDC ID token claims
5. Use a private window for faculty1 / admin1
6. http://localhost:9000/api/users -> admin1 only
7. Sign out of SSO: http://localhost:9000/logout (press the Log Out button)

## OIDC endpoints of the SSO server
- http://localhost:9000/.well-known/openid-configuration
- http://localhost:9000/oauth2/jwks

## Troubleshooting
- "Access denied for user root" -> change spring.datasource.username/password in sso-server application.properties.
- "Port 9000 / 8081 already in use" -> stop the old process or change server.port.
- Login page appears again and again -> make sure the three applications and the SSO server use different cookie names
  (already configured: SSO_SERVER_SESSION, STUDENT_APP_SESSION, LIBRARY_APP_SESSION, FACULTY_APP_SESSION).
- After restarting sso-server, open the applications in a new private window (the old tokens are no longer valid).
- Use localhost in the browser, not 127.0.0.1.
