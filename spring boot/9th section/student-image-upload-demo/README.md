# Student Profile Image Upload (REST + multipart)

Setup: MySQL running on localhost:3306. Update username/password in application.properties.
Run: mvn spring-boot:run   (database student_upload_db is created automatically)

| Method | URL | Body (Postman) |
|--------|-----|----------------|
| POST   | http://localhost:8080/students | form-data: name (Text), email (Text), image (File, optional) |
| POST   | http://localhost:8080/students/1/image | form-data: image (File) |
| GET    | http://localhost:8080/students/1/image | open in browser |
| GET    | http://localhost:8080/students/1 | - |
| GET    | http://localhost:8080/students | - |
| DELETE | http://localhost:8080/students/1/image | - |

Limit: 2MB per file, images only (image/png, image/jpeg ...).
