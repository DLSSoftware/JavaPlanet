package com.example.travelagent.service;

import com.example.travelagent.entity.AgentStep;
import com.example.travelagent.entity.Destination;
import com.example.travelagent.entity.Flight;
import com.example.travelagent.entity.Hotel;
import com.example.travelagent.repository.AgentStepRepository;
import com.example.travelagent.repository.DestinationRepository;
import com.example.travelagent.repository.FlightRepository;
import com.example.travelagent.repository.HotelRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

/**
 * The agent's tools. Each @Tool method is something the AI model can decide to run.
 * Every execution is saved as an AgentStep so the agent's work can be reviewed.
 */
@Service
public class TravelToolService {

    private final DestinationRepository destinationRepository;
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final AgentStepRepository stepRepository;
    private final ObjectMapper objectMapper;

    public TravelToolService(DestinationRepository destinationRepository,
                             FlightRepository flightRepository,
                             HotelRepository hotelRepository,
                             AgentStepRepository stepRepository,
                             ObjectMapper objectMapper) {
        this.destinationRepository = destinationRepository;
        this.flightRepository = flightRepository;
        this.hotelRepository = hotelRepository;
        this.stepRepository = stepRepository;
        this.objectMapper = objectMapper;
    }

    @Tool(name = "get_destination_info",
          description = "Returns the best season, weather, average daily expense in INR and main attractions of a destination city")
    public Object getDestinationInfo(
            @ToolParam(description = "Destination city name, for example Goa") String city,
            ToolContext toolContext) {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("city", city);

        Object output = destinationRepository.findByCityIgnoreCase(city)
                .<Object>map(destination -> destination)
                .orElse("No destination information available for " + city);
        return record(toolContext, "get_destination_info", input, output);
    }

    @Tool(name = "search_flights",
          description = "Finds available flights between two cities with price in INR and duration in hours")
    public Object searchFlights(
            @ToolParam(description = "Departure city") String origin,
            @ToolParam(description = "Arrival city") String destination,
            ToolContext toolContext) {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("origin", origin);
        input.put("destination", destination);

        List<Flight> flights = flightRepository.findByOriginIgnoreCaseAndDestinationIgnoreCase(origin, destination);
        Object output = flights.isEmpty()
                ? "No flights available from " + origin + " to " + destination : flights;
        return record(toolContext, "search_flights", input, output);
    }

    @Tool(name = "search_hotels",
          description = "Finds hotels in a city with price per night in INR. Use maxPricePerNight to filter, or 0 for no limit")
    public Object searchHotels(
            @ToolParam(description = "City name") String city,
            @ToolParam(description = "Maximum price per night in INR, or 0 for no limit") double maxPricePerNight,
            ToolContext toolContext) {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("city", city);
        input.put("maxPricePerNight", maxPricePerNight);

        List<Hotel> hotels = maxPricePerNight > 0
                ? hotelRepository.findByCityIgnoreCaseAndPricePerNightLessThanEqual(city, maxPricePerNight)
                : hotelRepository.findByCityIgnoreCase(city);
        Object output = hotels.isEmpty() ? "No hotels found in " + city + " for this price" : hotels;
        return record(toolContext, "search_hotels", input, output);
    }

    @Tool(name = "calculate_trip_budget",
          description = "Calculates the total trip cost in INR from flight price, hotel price per night, number of nights and daily expense. Always use this tool for money totals")
    public Object calculateTripBudget(
            @ToolParam(description = "Return flight price per person in INR") double flightPrice,
            @ToolParam(description = "Hotel price per night in INR") double hotelPricePerNight,
            @ToolParam(description = "Number of nights") int nights,
            @ToolParam(description = "Daily expense for food, local transport and activities in INR") double dailyExpense,
            ToolContext toolContext) {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("flightPrice", flightPrice);
        input.put("hotelPricePerNight", hotelPricePerNight);
        input.put("nights", nights);
        input.put("dailyExpense", dailyExpense);

        double hotelTotal = hotelPricePerNight * nights;
        double expenseTotal = dailyExpense * (nights + 1);
        Map<String, Object> output = new LinkedHashMap<>();
        output.put("flightCost", flightPrice);
        output.put("hotelCost", hotelTotal);
        output.put("expenseCost", expenseTotal);
        output.put("totalCost", flightPrice + hotelTotal + expenseTotal);
        return record(toolContext, "calculate_trip_budget", input, output);
    }

    // ---------------------------------------------------------------
    // Step recording
    // ---------------------------------------------------------------

    private Object record(ToolContext toolContext, String toolName, Map<String, Object> input, Object output) {
        Long planId = planId(toolContext);
        if (planId != null) {
            AgentStep step = new AgentStep();
            step.setPlanId(planId);
            step.setStepNo(stepRepository.countByPlanId(planId) + 1);
            step.setToolName(toolName);
            step.setToolInput(toJson(input));
            step.setToolOutput(toJson(output));
            step.setExecutedAt(LocalDateTime.now());
            stepRepository.save(step);
        }
        return output;
    }

    private Long planId(ToolContext toolContext) {
        if (toolContext == null || toolContext.getContext() == null) {
            return null;
        }
        Object value = toolContext.getContext().get("planId");
        return value == null ? null : Long.valueOf(String.valueOf(value));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }

    // ---------------------------------------------------------------
    // Sample data (prices in INR)
    // ---------------------------------------------------------------

    public void seedSampleData() {
        if (destinationRepository.count() > 0) {
            return;
        }
        addDestination("Goa", "India", "November to February", "Warm and sunny, 24-32 C in winter", 3000,
                "Baga Beach, Fort Aguada, Old Goa churches, Dudhsagar Falls");
        addDestination("Dubai", "UAE", "November to March", "Pleasant 22-30 C in winter, very hot in summer", 8000,
                "Burj Khalifa, Dubai Mall, Desert Safari, Palm Jumeirah");
        addDestination("Bangkok", "Thailand", "November to February", "Dry and warm, 25-33 C", 4000,
                "Grand Palace, Wat Arun, Chatuchak Market, Chao Phraya River cruise");
        addDestination("Paris", "France", "April to June", "Mild spring, 12-22 C", 12000,
                "Eiffel Tower, Louvre Museum, Notre-Dame, Seine River cruise");

        addFlight("IndiGo", "Hyderabad", "Goa", 9000, 2);
        addFlight("Air India", "Hyderabad", "Goa", 11000, 2);
        addFlight("Emirates", "Hyderabad", "Dubai", 32000, 4);
        addFlight("IndiGo", "Hyderabad", "Bangkok", 28000, 4);
        addFlight("Air France", "Hyderabad", "Paris", 65000, 10);

        addHotel("Beach Breeze Inn", "Goa", 3500, 3);
        addHotel("Palm Grove Resort", "Goa", 7500, 4);
        addHotel("Desert Pearl Hotel", "Dubai", 9000, 3);
        addHotel("Skyline Towers", "Dubai", 16000, 5);
        addHotel("Siam Comfort Stay", "Bangkok", 3000, 3);
        addHotel("Riverside Grand", "Bangkok", 8000, 4);
        addHotel("Montmartre Budget Hotel", "Paris", 8500, 3);
        addHotel("Le Grand Paris", "Paris", 22000, 5);
    }

    private void addDestination(String city, String country, String bestSeason, String weather,
                                double dailyExpense, String attractions) {
        Destination destination = new Destination();
        destination.setCity(city);
        destination.setCountry(country);
        destination.setBestSeason(bestSeason);
        destination.setWeatherSummary(weather);
        destination.setDailyExpense(dailyExpense);
        destination.setAttractions(attractions);
        destinationRepository.save(destination);
    }

    private void addFlight(String airline, String origin, String destination, double price, int hours) {
        Flight flight = new Flight();
        flight.setAirline(airline);
        flight.setOrigin(origin);
        flight.setDestination(destination);
        flight.setPrice(price);
        flight.setDurationHours(hours);
        flightRepository.save(flight);
    }

    private void addHotel(String name, String city, double pricePerNight, int stars) {
        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setCity(city);
        hotel.setPricePerNight(pricePerNight);
        hotel.setStarRating(stars);
        hotelRepository.save(hotel);
    }
}
