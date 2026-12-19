# student-rest-crud-demo  (9.1 REST Fundamentals)

Spring Boot 3.2.5 + Spring Data JPA + MySQL (Java 17). Student CRUD REST API.

## Run
1. Start MySQL. Database user is `root`, password is `password`
   (change in `src/main/resources/application.properties` if yours differs).
   The database `student_rest_db` is created automatically.
2. `mvn spring-boot:run`
3. Base URL: `http://localhost:8082/api/students`

---

## 1. Where to run which URL

| Operation | Method | URL | Run it in |
|-----------|--------|-----|-----------|
| Create | POST | `http://localhost:8082/api/students` | **Postman** (Body -> raw -> JSON) |
| Read all | GET | `http://localhost:8082/api/students` | Browser or Postman |
| Read one | GET | `http://localhost:8082/api/students/1` | Browser or Postman |
| Update | PUT | `http://localhost:8082/api/students/1` | **Postman** (Body -> raw -> JSON) |
| Delete | DELETE | `http://localhost:8082/api/students/1` | **Postman** |

A browser address bar can only send GET. POST, PUT and DELETE need Postman (or curl).
For POST and PUT add the header `Content-Type: application/json`.

## 2. Status codes used

| Situation | Status |
|-----------|--------|
| Read OK, update OK | 200 OK |
| Student created | 201 Created (with a `Location` header) |
| Student deleted | 204 No Content (empty body) |
| Invalid body (for example blank name) | 400 Bad Request |
| Student id does not exist | 404 Not Found |

---

## 3. Test in this order (Postman)

### Step 1: CREATE  ->  201 Created
POST http://localhost:8082/api/students
```json
{"name": "Arun Kumar", "email": "arun.kumar@gmail.com", "age": 20, "course": "Java"}
```
Response body:
```json
{"id": 1, "name": "Arun Kumar", "email": "arun.kumar@gmail.com", "age": 20, "course": "Java"}
```
Response header: `Location: http://localhost:8082/api/students/1`

Create two more (send each as a separate POST):
```json
{"name": "Bhavya Sri", "email": "bhavya@outlook.com", "age": 22, "course": "Spring Boot"}
{"name": "Charan Teja", "email": "charan@gmail.com", "age": 19, "course": "React"}
```

### Step 2: READ ALL  ->  200 OK
GET http://localhost:8082/api/students
```json
[
  {"id": 1, "name": "Arun Kumar",  "email": "arun.kumar@gmail.com", "age": 20, "course": "Java"},
  {"id": 2, "name": "Bhavya Sri",  "email": "bhavya@outlook.com",   "age": 22, "course": "Spring Boot"},
  {"id": 3, "name": "Charan Teja", "email": "charan@gmail.com",     "age": 19, "course": "React"}
]
```

### Step 3: READ ONE  ->  200 OK
GET http://localhost:8082/api/students/2
```json
{"id": 2, "name": "Bhavya Sri", "email": "bhavya@outlook.com", "age": 22, "course": "Spring Boot"}
```

### Step 4: UPDATE  ->  200 OK
PUT http://localhost:8082/api/students/2  (send ALL fields; they replace the old values)
```json
{"name": "Bhavya Sri", "email": "bhavya.sri@outlook.com", "age": 23, "course": "SQL"}
```
Response body:
```json
{"id": 2, "name": "Bhavya Sri", "email": "bhavya.sri@outlook.com", "age": 23, "course": "SQL"}
```

### Step 5: DELETE  ->  204 No Content
DELETE http://localhost:8082/api/students/3

The response has no body. Then `GET http://localhost:8082/api/students/3` returns 404.

---

## 4. Error cases

### 404 Not Found
GET http://localhost:8082/api/students/99
```json
{
  "timestamp": "2026-10-09T10:30:15.123+00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id 99",
  "path": "/api/students/99"
}
```
The same 404 is returned for `PUT` and `DELETE` on an id that does not exist.

### 400 Bad Request (invalid body)
POST http://localhost:8082/api/students
```json
{"name": "", "email": "abc", "age": 0, "course": ""}
```
Response (status 400):
```json
{
  "timestamp": "2026-10-09T10:30:15.123+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for object='student'. Error count: 5",
  "path": "/api/students"
}
```
(Field-by-field error messages are covered in topic 8.3.)

### 405 Method Not Allowed
`DELETE http://localhost:8082/api/students` (no id) returns 405, because that URL only supports GET and POST.

---

## 5. curl equivalents
```
curl -i -X POST http://localhost:8082/api/students -H "Content-Type: application/json" -d "{\"name\":\"Arun Kumar\",\"email\":\"arun.kumar@gmail.com\",\"age\":20,\"course\":\"Java\"}"
curl -i http://localhost:8082/api/students
curl -i http://localhost:8082/api/students/1
curl -i -X PUT http://localhost:8082/api/students/1 -H "Content-Type: application/json" -d "{\"name\":\"Arun Kumar\",\"email\":\"arun.kumar@gmail.com\",\"age\":21,\"course\":\"SQL\"}"
curl -i -X DELETE http://localhost:8082/api/students/1
```
