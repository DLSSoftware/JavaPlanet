# AI Marketing Asset and Banner Generator (Spring AI ImageModel + Spring Boot + MySQL)

Generates marketing images (banner, social post, poster) with the Spring AI ImageModel.
Every request is saved in MySQL (prompt, model, size, quality, latency, status); the picture itself is saved as a PNG file
in the folder generated-images/.

## Run
1. Install JDK 17, Maven 3.9+, MySQL 8.x.
2. Edit spring.datasource.password in src/main/resources/application.properties.
3. Set your key:
   - Windows (cmd): set OPENAI_API_KEY=sk-...
   - Linux/Mac:     export OPENAI_API_KEY=sk-...
4. mvn clean spring-boot:run
5. Open http://localhost:8080/  (simple generator page)

The database banner_generator_db is created automatically.
Without a real key the app starts, but every call is saved as FAILED.

## IMPORTANT: image model
OpenAI shut down dall-e-2 and dall-e-3 on 12 May 2026. This project uses gpt-image-1
(set in application.properties: spring.ai.openai.image.options.model and app.image.model).
- Sizes for gpt-image-1: 1024x1024, 1536x1024, 1024x1536.
- Quality values for gpt-image-1: low, medium, high.
- The "style" option does not exist for gpt-image-1, so the style is written into the prompt text.
- Your OpenAI organization may need to be verified before gpt-image-1 can be used.

## Where to run what
- Browser: every GET url, and the home page.
- Postman: the POST url (Body > raw > JSON).

## Endpoints
POST http://localhost:8080/api/assets/generate
     {"brand": "GreenLeaf Organics", "product": "cold-pressed green juice", "assetType": "BANNER",
      "idea": "Fresh green juice bottles on a wooden table with morning sunlight", "style": "bright, modern, minimal", "quality": "medium"}

     {"brand": "UrbanKicks", "product": "limited edition running shoes", "assetType": "SOCIAL_POST",
      "idea": "A pair of neon running shoes floating above a city skyline at sunset", "style": "bold, energetic", "quality": "high"}

     {"brand": "Brew Haven", "product": "winter coffee festival", "assetType": "POSTER",
      "idea": "Steaming coffee cup with snowflakes and warm lights", "style": "cozy, illustrated", "quality": "low"}

GET  http://localhost:8080/api/assets                       (latest 20)
GET  http://localhost:8080/api/assets?assetType=BANNER
GET  http://localhost:8080/api/assets/1
GET  http://localhost:8080/api/assets/1/image               (shows the picture in the browser)
GET  http://localhost:8080/api/assets/statistics
GET  http://localhost:8080/api/assets/options               (supported asset types and qualities)
GET  http://localhost:8080/actuator/health
GET  http://localhost:8080/actuator/metrics/gen_ai.client.operation
