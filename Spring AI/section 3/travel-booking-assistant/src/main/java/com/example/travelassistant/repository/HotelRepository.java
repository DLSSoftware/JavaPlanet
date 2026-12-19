package com.example.travelassistant.repository;

import com.example.travelassistant.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByCityIgnoreCaseOrderByPricePerNight(String city);
}
