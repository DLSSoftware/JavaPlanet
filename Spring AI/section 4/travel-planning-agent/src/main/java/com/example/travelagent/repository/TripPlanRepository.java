package com.example.travelagent.repository;

import com.example.travelagent.entity.TripPlan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TripPlanRepository extends JpaRepository<TripPlan, Long> {

    List<TripPlan> findAllByOrderByIdDesc();
}
