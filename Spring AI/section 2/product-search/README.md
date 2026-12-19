# Intelligent Product Search Engine (Spring AI Embeddings + MySQL)

## Setup
1. MySQL: CREATE DATABASE product_search;
2. Update username/password in src/main/resources/application.properties
3. Set your key:  export OPENAI_API_KEY=sk-...   (Windows: setx OPENAI_API_KEY "sk-...")
4. Run: mvn spring-boot:run   (port 8080)

## Step 1: load sample products (one embedding request)
POST http://localhost:8080/api/products/bulk
[
  {"name": "Steel Insulated Water Bottle", "description": "Double wall flask that keeps drinks cold for 24 hours and hot for 12 hours", "category": "Kitchen", "price": 899},
  {"name": "Noise Cancelling Headphones", "description": "Wireless over-ear headphones with deep bass and 30 hour battery", "category": "Electronics", "price": 7999},
  {"name": "Running Shoes", "description": "Lightweight breathable shoes with cushioned sole for jogging and marathons", "category": "Sports", "price": 3499},
  {"name": "Ergonomic Office Chair", "description": "Adjustable chair with lumbar support for long working hours", "category": "Furniture", "price": 6499},
  {"name": "Yoga Mat", "description": "Non-slip thick mat for yoga, stretching and home workouts", "category": "Sports", "price": 799},
  {"name": "Mechanical Keyboard", "description": "Backlit keyboard with tactile switches for typing and gaming", "category": "Electronics", "price": 2999},
  {"name": "Cast Iron Skillet", "description": "Heavy pan for frying, searing and baking on stove or oven", "category": "Kitchen", "price": 1499},
  {"name": "Smart Fitness Band", "description": "Wrist band that tracks steps, heart rate and sleep", "category": "Electronics", "price": 1999}
]

## Step 2: search
GET http://localhost:8080/api/products/search/semantic?query=something to keep my drinks cold&topK=3
GET http://localhost:8080/api/products/search/keyword?q=something to keep my drinks cold     (finds nothing)
GET http://localhost:8080/api/products/search/semantic?query=gear for staying fit at home

## Learn how embeddings work
POST http://localhost:8080/api/products/embed
  {"text": "wireless headphones"}
POST http://localhost:8080/api/products/similarity
  {"textA": "cheap laptop", "textB": "affordable notebook computer"}
POST http://localhost:8080/api/products          (add one product)
  {"name": "Laptop Stand", "description": "Foldable aluminium stand to raise your laptop", "category": "Electronics", "price": 999}
GET  http://localhost:8080/api/products
