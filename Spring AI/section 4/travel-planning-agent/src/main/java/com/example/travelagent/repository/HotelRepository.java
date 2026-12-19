package com.example.travelagent.repository;

import com.example.travelagent.entity.Hotel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByCityIgnoreCase(String city);

    List<Hotel> findByCityIgnoreCaseAndPricePerNightLessThanEqual(String city, double pricePerNight);
}
