# student-openapi-demo (19.1 OpenAPI Documentation)

Prerequisite: MySQL running locally. Update username/password in src/main/resources/application.properties.

Run:
    mvn spring-boot:run

## Documentation URLs (open in the browser)

Swagger UI (interactive)  : http://localhost:8080/swagger-ui.html
OpenAPI document (JSON)   : http://localhost:8080/v3/api-docs
OpenAPI document (YAML)   : http://localhost:8080/v3/api-docs.yaml

## Endpoints (Postman or Swagger UI) - base URL http://localhost:8080

POST   /students                      body: {"name":"Ravi Kumar","email":"ravi@mail.com","department":"CSE"}
GET    /students
GET    /students/1
GET    /students/department/CSE
GET    /students/search?name=ravi
PUT    /students/1                    body: {"name":"Ravi Reddy","email":"ravi@mail.com","department":"IT"}
DELETE /students/1
