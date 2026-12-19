package com.example.travelassistant.repository;

import com.example.travelassistant.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingRef(String bookingRef);

    List<Booking> findByCustomerIdOrderByIdDesc(String customerId);
}
