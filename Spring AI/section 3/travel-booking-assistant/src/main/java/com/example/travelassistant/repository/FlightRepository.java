package com.example.travelassistant.repository;

import com.example.travelassistant.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findByOriginIgnoreCaseAndDestinationIgnoreCaseAndTravelDateOrderByDepartureTime(
            String origin, String destination, LocalDate travelDate);

    Optional<Flight> findByFlightNumber(String flightNumber);
}
