package com.example.travelassistant.service;

import com.example.travelassistant.entity.Booking;
import com.example.travelassistant.entity.Flight;
import com.example.travelassistant.entity.Hotel;
import com.example.travelassistant.repository.BookingRepository;
import com.example.travelassistant.repository.FlightRepository;
import com.example.travelassistant.repository.HotelRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Plain travel business logic. The REST controller and the LLM tools both use it. */
@Service
public class TravelService {

    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;

    public TravelService(FlightRepository flightRepository, HotelRepository hotelRepository,
                         BookingRepository bookingRepository) {
        this.flightRepository = flightRepository;
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Flight> searchFlights(String origin, String destination, LocalDate date) {
        return flightRepository
                .findByOriginIgnoreCaseAndDestinationIgnoreCaseAndTravelDateOrderByDepartureTime(origin, destination, date)
                .stream().filter(f -> f.getSeatsAvailable() > 0).toList();
    }

    public List<Hotel> searchHotels(String city, BigDecimal maxPricePerNight) {
        return hotelRepository.findByCityIgnoreCaseOrderByPricePerNight(city).stream()
                .filter(h -> h.getRoomsAvailable() > 0)
                .filter(h -> maxPricePerNight == null || h.getPricePerNight().compareTo(maxPricePerNight) <= 0)
                .toList();
    }

    @Transactional
    public Booking bookFlight(String customerId, String flightNumber) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber == null ? "" : flightNumber.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Flight not found: " + flightNumber));
        if (flight.getSeatsAvailable() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No seats left on " + flightNumber);
        }
        flight.setSeatsAvailable(flight.getSeatsAvailable() - 1);
        flightRepository.save(flight);

        String description = flight.getFlightNumber() + " " + flight.getOrigin() + " to " + flight.getDestination()
                + " on " + flight.getTravelDate() + " at " + flight.getDepartureTime();
        return bookingRepository.save(new Booking(newReference(), customerId, "FLIGHT",
                flight.getFlightNumber(), description, flight.getPrice()));
    }

    @Transactional
    public Booking bookHotel(String customerId, Long hotelId, int nights) {
        if (nights < 1 || nights > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nights must be between 1 and 30");
        }
        Hotel hotel = hotelRepository.findById(hotelId == null ? -1L : hotelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found: " + hotelId));
        if (hotel.getRoomsAvailable() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No rooms left in " + hotel.getName());
        }
        hotel.setRoomsAvailable(hotel.getRoomsAvailable() - 1);
        hotelRepository.save(hotel);

        String description = hotel.getName() + ", " + hotel.getCity() + " for " + nights + " night(s)";
        BigDecimal amount = hotel.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        return bookingRepository.save(new Booking(newReference(), customerId, "HOTEL",
                String.valueOf(hotel.getId()), description, amount));
    }

    @Transactional
    public Booking cancel(String customerId, String bookingRef) {
        Booking booking = bookingRepository.findByBookingRef(bookingRef == null ? "" : bookingRef.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + bookingRef));
        if (!booking.getCustomerId().equals(customerId)) {
            // a customer can only cancel their own bookings
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + bookingRef);
        }
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking is already cancelled");
        }
        if ("FLIGHT".equals(booking.getBookingType())) {
            flightRepository.findByFlightNumber(booking.getItemRef()).ifPresent(f -> {
                f.setSeatsAvailable(f.getSeatsAvailable() + 1);
                flightRepository.save(f);
            });
        } else {
            hotelRepository.findById(Long.parseLong(booking.getItemRef())).ifPresent(h -> {
                h.setRoomsAvailable(h.getRoomsAvailable() + 1);
                hotelRepository.save(h);
            });
        }
        booking.setStatus("CANCELLED");
        return bookingRepository.save(booking);
    }

    public List<Booking> myBookings(String customerId, String status) {
        return bookingRepository.findByCustomerIdOrderByIdDesc(customerId).stream()
                .filter(b -> status == null || status.isBlank() || b.getStatus().equalsIgnoreCase(status.trim()))
                .toList();
    }

    private String newReference() {
        return "BK" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }
}
