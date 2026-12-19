# Corporate Employee Self-Service Portal - Session Management

Run: database portal_db is auto-created. Start with `mvn spring-boot:run`

Logins: john / john123 (EMPLOYEE), priya / priya123 (EMPLOYEE), admin / admin123 (ADMIN)
Session timeout: 2 minutes idle. Max sessions per user: 1 (new login ends the old session).

Browser:  http://localhost:8080/login   (default login page) -> opens /api/profile
Postman:
  POST http://localhost:8080/login  (x-www-form-urlencoded: username=john, password=john123)
  GET  http://localhost:8080/api/profile
  GET  http://localhost:8080/api/sessions/my
  POST http://localhost:8080/api/sessions/logout-others
  GET  http://localhost:8080/api/admin/sessions                    (ADMIN)
  POST http://localhost:8080/api/admin/sessions/john/expire        (ADMIN)
  GET/POST http://localhost:8080/logout

To test concurrent login use two clients (for example normal and incognito browser windows,
or the browser and Postman) with the same user.
To reject the second login instead of ending the first session, set app.session.prevent-login=true
