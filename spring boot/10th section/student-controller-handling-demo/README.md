# Student Controller-level Exception Handling Demo

Setup: MySQL on localhost:3306. Update username/password in application.properties.
Run: mvn spring-boot:run   (database student_handling_db is created automatically)

Valid JSON: {"name":"Ravi","email":"ravi@mail.com","course":"Java Full Stack","age":22}

| Method | URL | Body | Expected |
|--------|-----|------|----------|
| POST | /students | valid JSON | 201 |
| POST | /students | {"name":"","email":"a@b.com","course":"Java","age":22} | 400 Student name is required |
| POST | /students | {"name":"Ravi","email":"ravimail.com","course":"Java","age":22} | 400 A valid email is required |
| POST | /students | {"name":"Ravi","email":"x@mail.com","course":"Java","age":5} | 400 Age must be between 15 and 60 |
| POST | /students | same valid JSON again | 409 duplicate email |
| GET | /students | - | 200 |
| GET | /students/1 | - | 200 |
| GET | /students/999 | - | 404 |
| PUT | /students/1 | valid JSON with changes | 200 |
| PUT | /students/999 | valid JSON | 404 |
| DELETE | /students/1 | - | 200 |
| DELETE | /students/999 | - | 404 |
