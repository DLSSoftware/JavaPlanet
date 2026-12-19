package com.example.travelagent.service;

import com.example.travelagent.entity.AgentStep;
import com.example.travelagent.entity.Destination;
import com.example.travelagent.entity.Flight;
import com.example.travelagent.entity.Hotel;
import com.example.travelagent.entity.TripPlan;
import com.example.travelagent.repository.AgentStepRepository;
import com.example.travelagent.repository.DestinationRepository;
import com.example.travelagent.repository.FlightRepository;
import com.example.travelagent.repository.HotelRepository;
import com.example.travelagent.repository.TripPlanRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * The agent. It gives the AI model a goal, instructions for planning and reasoning,
 * and the tools. Spring AI then runs the loop: the model decides which tool to call,
 * Spring runs it, the result goes back to the model, until the final answer is ready.
 */
@Service
public class TravelAgentService {

    private static final String SYSTEM_PROMPT = """
            You are a personal travel planning agent. Work in this order:
            1. PLAN: first write a short numbered plan of the steps you will take.
            2. ACT: use the tools to collect real data. Never invent flights, hotels, prices or destination facts.
            3. REASON: compare the options against the traveller's budget, season and preferences.
            4. Use the calculate_trip_budget tool for every money total. If the budget is exceeded,
               choose cheaper options and calculate again.
            5. ANSWER: give a day-by-day itinerary with the chosen flight, hotel, attractions,
               a budget breakdown and a short explanation of why you chose them.
            All prices are in INR. If a city is not available in the tools, say so clearly.
            """;

    private final ChatClient chatClient;
    private final TravelToolService toolService;
    private final TripPlanRepository planRepository;
    private final AgentStepRepository stepRepository;
    private final DestinationRepository destinationRepository;
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;

    public TravelAgentService(ChatClient.Builder chatClientBuilder,
                              TravelToolService toolService,
                              TripPlanRepository planRepository,
                              AgentStepRepository stepRepository,
                              DestinationRepository destinationRepository,
                              FlightRepository flightRepository,
                              HotelRepository hotelRepository) {
        this.chatClient = chatClientBuilder.build();
        this.toolService = toolService;
        this.planRepository = planRepository;
        this.stepRepository = stepRepository;
        this.destinationRepository = destinationRepository;
        this.flightRepository = flightRepository;
        this.hotelRepository = hotelRepository;
    }

    public Map<String, Object> plan(String userRequest) {
        if (userRequest == null || userRequest.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request is required");
        }

        TripPlan plan = new TripPlan();
        plan.setUserRequest(userRequest);
        plan.setStatus("RUNNING");
        plan.setCreatedAt(LocalDateTime.now());
        plan = planRepository.save(plan);

        Map<String, Object> toolContext = new HashMap<>();
        toolContext.put("planId", plan.getId());

        try {
            String answer = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(userRequest)
                    .tools(toolService)
                    .toolContext(toolContext)
                    .call()
                    .content();
            plan.setFinalAnswer(answer);
            plan.setStatus("COMPLETED");
        } catch (Exception e) {
            plan.setFinalAnswer("The agent failed: " + e.getMessage());
            plan.setStatus("FAILED");
        }
        plan = planRepository.save(plan);

        return details(plan.getId());
    }

    public Map<String, Object> details(Long planId) {
        TripPlan plan = planRepository.findById(planId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not found: " + planId));
        List<AgentStep> steps = stepRepository.findByPlanIdOrderByStepNoAsc(planId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("planId", plan.getId());
        result.put("status", plan.getStatus());
        result.put("userRequest", plan.getUserRequest());
        result.put("finalAnswer", plan.getFinalAnswer());
        result.put("toolSteps", steps);
        return result;
    }

    public List<TripPlan> listPlans() {
        return planRepository.findAllByOrderByIdDesc();
    }

    public List<Destination> listDestinations() {
        return destinationRepository.findAll();
    }

    public List<Flight> listFlights() {
        return flightRepository.findAll();
    }

    public List<Hotel> listHotels() {
        return hotelRepository.findAll();
    }
}
