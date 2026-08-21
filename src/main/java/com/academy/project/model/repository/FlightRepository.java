package com.academy.project.model.repository;

import com.academy.project.model.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    List<Flight> findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(Long roureId, LocalDateTime now);
    boolean existsByRouteIdAndDepartureTime(Long routeId, LocalDateTime departureTime);
}
