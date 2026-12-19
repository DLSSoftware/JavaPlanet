package com.example.travelassistant.controller;

import com.example.travelassistant.entity.Booking;
import com.example.travelassistant.entity.Flight;
import com.example.travelassistant.entity.Hotel;
import com.example.travelassistant.entity.ToolSetting;
import com.example.travelassistant.service.ToolRegistryService;
import com.example.travelassistant.service.TravelAssistantService;
import com.example.travelassistant.service.TravelService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TravelController {

    public record ChatRequest(String customerId, String message) {
    }

    public record ToolUpdateRequest(String description, Boolean enabled) {
    }

    private final TravelService travelService;
    private final ToolRegistryService toolRegistryService;
    private final TravelAssistantService assistantService;

    public TravelController(TravelService travelService, ToolRegistryService toolRegistryService,
                            TravelAssistantService assistantService) {
        this.travelService = travelService;
        this.toolRegistryService = toolRegistryService;
        this.assistantService = assistantService;
    }

    // ---------- AI assistant ----------

    @PostMapping("/travel/chat")
    public Map<String, Object> chat(@RequestBody ChatRequest request) {
        if (request.customerId() == null || request.customerId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        if (request.message() == null || request.message().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message is required");
        }
        return assistantService.chat(request.customerId().trim(), request.message());
    }

    // ---------- dynamic tool management ----------

    @GetMapping("/tools")
    public List<ToolSetting> tools() {
        return toolRegistryService.listSettings();
    }

    @PutMapping("/tools/{toolName}")
    public ToolSetting updateTool(@PathVariable String toolName, @RequestBody ToolUpdateRequest request) {
        return toolRegistryService.updateSetting(toolName, request.description(), request.enabled());
    }

    // ---------- normal REST APIs (same logic the tools use) ----------

    @GetMapping("/flights")
    public List<Flight> flights(@RequestParam String origin, @RequestParam String destination,
                                @RequestParam String date) {
        return travelService.searchFlights(origin, destination, LocalDate.parse(date));
    }

    @GetMapping("/hotels")
    public List<Hotel> hotels(@RequestParam String city, @RequestParam(required = false) BigDecimal maxPrice) {
        return travelService.searchHotels(city, maxPrice);
    }

    @GetMapping("/bookings/{customerId}")
    public List<Booking> bookings(@PathVariable String customerId,
                                  @RequestParam(required = false) String status) {
        return travelService.myBookings(customerId, status);
    }
}
