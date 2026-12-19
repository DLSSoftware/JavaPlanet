# Multimodal AI with Spring AI - Image, Audio and Text Processing
Use case: AI Image and Document Understanding System

## Run
1. Start MySQL 8.x (user root / password root, or change application.properties)
2. Set your key:  export OPENAI_API_KEY=sk-...      (Windows: setx OPENAI_API_KEY "sk-...")
3. mvn spring-boot:run      (http://localhost:8080)

## Postman: Body -> form-data (key "file" must be type File)
POST /api/image/analyze      file = photo / invoice / receipt (png, jpg, webp, gif)   question = (optional) "What is the total amount?"
POST /api/document/analyze   file = report.pdf or notes.txt                            question = (optional) "List all deadlines"
POST /api/audio/analyze      file = meeting.mp3 (mp3, wav, m4a, webm ...)              question = (optional) "List the action items"

## Follow-up questions (JSON body) on a document or an audio recording
POST /api/analyses/{id}/ask      {"question":"Who is responsible for the budget?"}

## History
GET /api/analyses
GET /api/analyses?type=IMAGE          (IMAGE, DOCUMENT or AUDIO)
GET /api/analyses/{id}

## curl examples
curl -F "file=@invoice.png" -F "question=What is the total amount?" http://localhost:8080/api/image/analyze
curl -F "file=@report.pdf" http://localhost:8080/api/document/analyze
curl -F "file=@meeting.mp3" http://localhost:8080/api/audio/analyze

Note: a scanned PDF contains only pictures and has no text. Upload a page of it as an image instead.
