package com.example.travelagent.controller;

import com.example.travelagent.entity.Destination;
import com.example.travelagent.entity.Flight;
import com.example.travelagent.entity.Hotel;
import com.example.travelagent.entity.TripPlan;
import com.example.travelagent.service.TravelAgentService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class TravelAgentController {

    private final TravelAgentService service;

    public TravelAgentController(TravelAgentService service) {
        this.service = service;
    }

    @PostMapping("/plan")
    public Map<String, Object> plan(@RequestBody Map<String, String> body) {
        return service.plan(body.get("request"));
    }

    @GetMapping("/plans")
    public List<TripPlan> plans() {
        return service.listPlans();
    }

    @GetMapping("/plans/{planId}")
    public Map<String, Object> planDetails(@PathVariable Long planId) {
        return service.details(planId);
    }

    @GetMapping("/destinations")
    public List<Destination> destinations() {
        return service.listDestinations();
    }

    @GetMapping("/flights")
    public List<Flight> flights() {
        return service.listFlights();
    }

    @GetMapping("/hotels")
    public List<Hotel> hotels() {
        return service.listHotels();
    }
}
