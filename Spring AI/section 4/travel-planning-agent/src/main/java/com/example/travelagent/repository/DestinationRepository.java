package com.example.travelagent.repository;

import com.example.travelagent.entity.Destination;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {

    Optional<Destination> findByCityIgnoreCase(String city);
}
