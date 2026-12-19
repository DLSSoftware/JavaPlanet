# Student Global Exception Handling Demo (@RestControllerAdvice)

Setup: MySQL on localhost:3306. Update username/password in application.properties.
Run: mvn spring-boot:run   (database student_global_db is created automatically)

Valid student: {"name":"Ravi","email":"ravi@mail.com","age":22}
Valid course:  {"title":"Java Full Stack","durationInMonths":6}

| Method | URL | Body | Expected |
|--------|-----|------|----------|
| POST | /students | valid student | 201 |
| POST | /students | {"name":"","email":"a@b.com","age":22} | 400 Student name is required |
| POST | /students | {"name":"Ravi","email":"ravimail.com","age":22} | 400 A valid email is required |
| POST | /students | {"name":"Ravi","email":"x@mail.com","age":5} | 400 Age must be between 15 and 60 |
| POST | /students | same valid student again | 409 duplicate email |
| POST | /students | {"name":"Ravi", | 400 Malformed JSON request body |
| GET | /students/999 | - | 404 Student not found |
| GET | /students/abc | - | 400 Invalid value 'abc' for parameter 'id' |
| PUT | /students/999 | valid student | 404 |
| DELETE | /students/999 | - | 404 |
| POST | /courses | valid course | 201 |
| POST | /courses | {"title":"","durationInMonths":6} | 400 Course title is required |
| GET | /courses/999 | - | 404 Course not found |
