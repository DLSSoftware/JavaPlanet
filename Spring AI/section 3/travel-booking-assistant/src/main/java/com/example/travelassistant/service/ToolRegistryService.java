package com.example.travelassistant.service;

import com.example.travelassistant.entity.Booking;
import com.example.travelassistant.entity.Flight;
import com.example.travelassistant.entity.Hotel;
import com.example.travelassistant.entity.ToolSetting;
import com.example.travelassistant.repository.ToolSettingRepository;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * FUNCTION CALLING + DYNAMIC TOOL EXECUTION.
 * Each tool is a plain Java function wrapped in a FunctionToolCallback (no annotations).
 * The list of tools is built from MySQL on EVERY request, so enabling, disabling or
 * re-describing a tool takes effect immediately, without a restart.
 */
@Service
public class ToolRegistryService {

    private static final Logger log = LoggerFactory.getLogger(ToolRegistryService.class);

    // ---- input types: the model fills these fields; the descriptions guide it ----

    public record SearchFlightsRequest(
            @JsonPropertyDescription("Origin city code, for example HYD") String origin,
            @JsonPropertyDescription("Destination city code, for example BLR") String destination,
            @JsonPropertyDescription("Travel date in yyyy-MM-dd format") String date) {
    }

    public record SearchHotelsRequest(
            @JsonPropertyDescription("City name, for example Bangalore") String city,
            @JsonPropertyDescription("Maximum price per night, optional") BigDecimal maxPricePerNight) {
    }

    public record BookFlightRequest(
            @JsonPropertyDescription("Flight number from the flight search, for example 6E1001") String flightNumber) {
    }

    public record BookHotelRequest(
            @JsonPropertyDescription("Hotel id from the hotel search") Long hotelId,
            @JsonPropertyDescription("Number of nights to stay") int nights) {
    }

    public record CancelBookingRequest(
            @JsonPropertyDescription("Booking reference, for example BK1A2B3C") String bookingRef) {
    }

    public record MyBookingsRequest(
            @JsonPropertyDescription("Optional status filter: CONFIRMED or CANCELLED") String status) {
    }

    private final ToolSettingRepository toolSettingRepository;
    private final TravelService travelService;

    public ToolRegistryService(ToolSettingRepository toolSettingRepository, TravelService travelService) {
        this.toolSettingRepository = toolSettingRepository;
        this.travelService = travelService;
    }

    // ---------- tool management (used by the controller) ----------

    public List<ToolSetting> listSettings() {
        return toolSettingRepository.findAll();
    }

    public ToolSetting updateSetting(String toolName, String description, Boolean enabled) {
        ToolSetting setting = toolSettingRepository.findByToolName(toolName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tool not found: " + toolName));
        if (description != null && !description.isBlank()) {
            setting.setDescription(description.trim());
        }
        if (enabled != null) {
            setting.setEnabled(enabled);
        }
        return toolSettingRepository.save(setting);
    }

    // ---------- dynamic tool list (used by the assistant on every request) ----------

    public List<ToolCallback> enabledCallbacks() {
        List<ToolCallback> callbacks = new ArrayList<>();
        for (ToolSetting setting : toolSettingRepository.findByEnabledTrue()) {
            ToolCallback callback = build(setting);
            if (callback != null) {
                callbacks.add(callback);
            }
        }
        return callbacks;
    }

    private ToolCallback build(ToolSetting setting) {
        String name = setting.getToolName();
        String description = setting.getDescription();

        switch (name) {
            case "searchFlights":
                return FunctionToolCallback.builder(name, (SearchFlightsRequest r) -> searchFlights(r))
                        .description(description).inputType(SearchFlightsRequest.class).build();
            case "searchHotels":
                return FunctionToolCallback.builder(name, (SearchHotelsRequest r) -> searchHotels(r))
                        .description(description).inputType(SearchHotelsRequest.class).build();
            case "bookFlight":
                // BiFunction version: the second argument is the hidden ToolContext (customerId)
                return FunctionToolCallback.builder(name, (BookFlightRequest r, ToolContext ctx) -> bookFlight(r, ctx))
                        .description(description).inputType(BookFlightRequest.class).build();
            case "bookHotel":
                return FunctionToolCallback.builder(name, (BookHotelRequest r, ToolContext ctx) -> bookHotel(r, ctx))
                        .description(description).inputType(BookHotelRequest.class).build();
            case "cancelBooking":
                return FunctionToolCallback.builder(name, (CancelBookingRequest r, ToolContext ctx) -> cancelBooking(r, ctx))
                        .description(description).inputType(CancelBookingRequest.class).build();
            case "getMyBookings":
                return FunctionToolCallback.builder(name, (MyBookingsRequest r, ToolContext ctx) -> getMyBookings(r, ctx))
                        .description(description).inputType(MyBookingsRequest.class).build();
            default:
                return null;
        }
    }

    // ---------- the functions the model can execute ----------

    private List<String> searchFlights(SearchFlightsRequest r) {
        log.info("TOOL CALLED: searchFlights({}, {}, {})", r.origin(), r.destination(), r.date());
        try {
            List<String> lines = new ArrayList<>();
            for (Flight f : travelService.searchFlights(r.origin(), r.destination(), LocalDate.parse(r.date()))) {
                lines.add(f.getFlightNumber() + " | " + f.getOrigin() + " to " + f.getDestination() + " | "
                        + f.getTravelDate() + " " + f.getDepartureTime() + " | price " + f.getPrice()
                        + " | seats " + f.getSeatsAvailable());
            }
            return lines.isEmpty() ? List.of("No flights found for that route and date") : lines;
        } catch (DateTimeParseException e) {
            return List.of("Failed: date must be in yyyy-MM-dd format");
        }
    }

    private List<String> searchHotels(SearchHotelsRequest r) {
        log.info("TOOL CALLED: searchHotels({}, {})", r.city(), r.maxPricePerNight());
        List<String> lines = new ArrayList<>();
        for (Hotel h : travelService.searchHotels(r.city(), r.maxPricePerNight())) {
            lines.add("hotelId " + h.getId() + " | " + h.getName() + " | " + h.getCity() + " | "
                    + h.getStars() + " star | price per night " + h.getPricePerNight()
                    + " | rooms " + h.getRoomsAvailable());
        }
        return lines.isEmpty() ? List.of("No hotels found for that city and budget") : lines;
    }

    private String bookFlight(BookFlightRequest r, ToolContext ctx) {
        String customerId = customerId(ctx);
        log.info("TOOL CALLED: bookFlight({}) for {}", r.flightNumber(), customerId);
        try {
            Booking b = travelService.bookFlight(customerId, r.flightNumber());
            return "Booked. Reference " + b.getBookingRef() + " | " + b.getDescription() + " | amount " + b.getAmount();
        } catch (ResponseStatusException e) {
            return "Booking failed: " + e.getReason();
        }
    }

    private String bookHotel(BookHotelRequest r, ToolContext ctx) {
        String customerId = customerId(ctx);
        log.info("TOOL CALLED: bookHotel({}, {} nights) for {}", r.hotelId(), r.nights(), customerId);
        try {
            Booking b = travelService.bookHotel(customerId, r.hotelId(), r.nights());
            return "Booked. Reference " + b.getBookingRef() + " | " + b.getDescription() + " | amount " + b.getAmount();
        } catch (ResponseStatusException e) {
            return "Booking failed: " + e.getReason();
        }
    }

    private String cancelBooking(CancelBookingRequest r, ToolContext ctx) {
        String customerId = customerId(ctx);
        log.info("TOOL CALLED: cancelBooking({}) for {}", r.bookingRef(), customerId);
        try {
            Booking b = travelService.cancel(customerId, r.bookingRef());
            return "Cancelled booking " + b.getBookingRef() + " (" + b.getDescription() + ")";
        } catch (ResponseStatusException e) {
            return "Cancellation failed: " + e.getReason();
        }
    }

    private List<String> getMyBookings(MyBookingsRequest r, ToolContext ctx) {
        String customerId = customerId(ctx);
        log.info("TOOL CALLED: getMyBookings({}) for {}", r.status(), customerId);
        List<String> lines = new ArrayList<>();
        for (Booking b : travelService.myBookings(customerId, r.status())) {
            lines.add(b.getBookingRef() + " | " + b.getBookingType() + " | " + b.getDescription()
                    + " | amount " + b.getAmount() + " | " + b.getStatus());
        }
        return lines.isEmpty() ? List.of("No bookings found") : lines;
    }

    // The customer id travels in the ToolContext, so the model never sees or changes it
    private String customerId(ToolContext ctx) {
        return String.valueOf(ctx.getContext().get("customerId"));
    }
}
