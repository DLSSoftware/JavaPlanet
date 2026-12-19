# Google Login Using OAuth2 - Online Learning Management System

Spring Boot 3.3.x | Java 17 | Maven | MySQL 8.x | Port 8080

## 1. Create Google credentials
1. https://console.cloud.google.com -> create/select a project
2. APIs & Services -> OAuth consent screen -> External -> add your Gmail as a test user
3. APIs & Services -> Credentials -> Create Credentials -> OAuth client ID -> Web application
4. Authorized redirect URI: http://localhost:8080/login/oauth2/code/google
5. Put Client ID and Client Secret in application.properties
   (or set env variables GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET)

## 2. Run
1. Start MySQL (root/root - change in application.properties if different). Database lms_google_demo is auto-created.
2. mvn spring-boot:run

## 3. Faculty vs Student
Emails in `lms.faculty-emails` (application.properties) become FACULTY, all others STUDENT.

## URLs
| Method | URL | Who | Where to run |
|---|---|---|---|
| GET | http://localhost:8080/ | public | browser |
| GET | http://localhost:8080/oauth2/authorization/google | public (starts Google login) | browser |
| GET | http://localhost:8080/dashboard | signed in | browser |
| GET | http://localhost:8080/api/me | signed in | browser |
| GET | http://localhost:8080/api/courses | signed in | browser |
| POST | http://localhost:8080/api/faculty/courses | FACULTY only | Postman with JSESSIONID cookie (see below) |
| GET | http://localhost:8080/logout | - | browser (use the POST /logout if your browser asks) |

## POST payload
POST http://localhost:8080/api/faculty/courses
{"title":"Java Programming","description":"Core Java for beginners"}

## Testing the POST in Postman
Sign in through the browser first, then copy the JSESSIONID cookie value (browser DevTools -> Application -> Cookies)
and add the header   Cookie: JSESSIONID=<value>   in Postman.
