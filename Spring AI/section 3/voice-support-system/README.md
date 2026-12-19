# Audio Transcription and Text-to-Speech Integration with Spring AI
Use case: Voice-Based AI Customer Support System

## Run
1. Start MySQL 8.x (user root / password root, or change application.properties)
2. Set your key:  export OPENAI_API_KEY=sk-...      (Windows: setx OPENAI_API_KEY "sk-...")
3. mvn spring-boot:run      (http://localhost:8080)
Demo data is created on first start: FAQs, and orders for CUST101 (ORD5001, ORD5002) and CUST102 (ORD6001).

## How to get a test recording without a microphone
1. POST /api/audio/speak   {"text":"Hello, where is my order ORD5001?"}
2. In Postman click "Save Response" -> "Save to a file" and name it question.mp3
3. Upload question.mp3 to /api/voice/support (below)

## Endpoints
POST /api/audio/speak            JSON  {"text":"Thank you for calling ShopEasy support"}      -> mp3 audio (Postman: Send and Download)
POST /api/audio/transcribe       form-data: file = question.mp3                                -> transcript text
POST /api/voice/support          form-data: file = question.mp3, customerId = CUST101           -> transcript, reply text, audio URLs
GET  /api/voice/{id}/reply-audio                                                                -> the spoken reply (mp3)
GET  /api/voice/{id}/question-audio                                                             -> the customer's original recording
GET  /api/voice/interactions?customerId=CUST101
GET  /api/voice/{id}
POST /api/support/text           {"customerId":"CUST101","message":"What is your return policy?"}  -> text-only test of the assistant

## Support data
GET  /api/faqs
POST /api/faqs                   {"topic":"Gift wrapping","answer":"Gift wrapping is available for 49 rupees per item."}
GET  /api/orders/CUST101

## Voice settings (application.properties)
Voices: alloy, echo, fable, onyx, nova, shimmer     Speed: 0.25 to 4.0     Format: mp3
