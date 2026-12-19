# Function Calling and Dynamic Tool Execution with Spring AI
Use case: Smart Travel Booking Assistant

## Run
1. Start MySQL 8.x (user root / password root, or change application.properties)
2. Set your key:  export OPENAI_API_KEY=sk-...      (Windows: setx OPENAI_API_KEY "sk-...")
3. mvn spring-boot:run      (http://localhost:8080)
Demo data is created on first start: flights for the next 5 days (HYD, BLR, DEL, BOM) and hotels in
Bangalore, Delhi, Mumbai, Hyderabad. Watch the console: every tool call prints "TOOL CALLED: ...".

## Dynamic tools (stored in MySQL table tool_settings)
GET  /api/tools
PUT  /api/tools/bookFlight        {"enabled": false}
PUT  /api/tools/searchHotels      {"description": "Search hotels in a city. Always pass a maximum price when the user mentions a budget"}

## Travel assistant
POST /api/travel/chat   {"customerId":"CUST101","message":"Find flights from Hyderabad to Bangalore tomorrow"}
POST /api/travel/chat   {"customerId":"CUST101","message":"Book the cheapest one"}                    (send the flight number if the model asks)
POST /api/travel/chat   {"customerId":"CUST101","message":"Show hotels in Bangalore under 5000 per night"}
POST /api/travel/chat   {"customerId":"CUST101","message":"Book hotelId 1 for 2 nights"}
POST /api/travel/chat   {"customerId":"CUST101","message":"Show my bookings"}
POST /api/travel/chat   {"customerId":"CUST101","message":"Cancel booking BK1A2B3C"}                   (use a real reference)
POST /api/travel/chat   {"customerId":"CUST202","message":"Cancel booking BK1A2B3C"}                   (another customer cannot cancel it)

## Normal REST endpoints
GET /api/flights?origin=HYD&destination=BLR&date=YYYY-MM-DD
GET /api/hotels?city=Bangalore&maxPrice=5000
GET /api/bookings/CUST101?status=CONFIRMED
