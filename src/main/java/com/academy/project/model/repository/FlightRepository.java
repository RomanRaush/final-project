package com.academy.project.model.repository;

import com.academy.project.model.projection.FlightSearchProjection;
import com.academy.project.model.entity.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    List<Flight> findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(Long roureId, LocalDateTime now);
    boolean existsByRouteIdAndDepartureTime(Long routeId, LocalDateTime departureTime);
    Optional<Flight> findByFlightNumber(String flightNumber);

    @Query("SELECT f.flightNumber AS flightNumber, " +
            "f.departureTime AS departureTime, " +
            "f.arrivalTime AS arrivalTime, " +
            "f.currentPrice AS currentPrice, " +
            "r.departureCity.name AS departureCityName, " +
            "r.arrivalCity.name AS arrivalCityName " +
            "FROM Flight f JOIN f.route r " +
            "WHERE r.departureCity.id = :departureCityId " +
            "AND r.arrivalCity.id = :arrivalCityId " +
            "AND f.departureTime BETWEEN :start AND :end")
    Page<FlightSearchProjection> searchFlights(
            @Param("departureCityId") Long departureCityId,
            @Param("arrivalCityId") Long arrivalCityId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable);

    List<Flight> findByRouteIdAndDepartureTimeBetweenOrderByDepartureTimeAsc(
            Long routeId, LocalDateTime start, LocalDateTime end);
    Page<Flight> findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(Long routeId,
                                                                           LocalDateTime now,
                                                                           Pageable pageable);
    Page<Flight> findByRouteIdAndDepartureTimeBetweenOrderByDepartureTimeAsc(Long routeId,
                                                                             LocalDateTime start,
                                                                             LocalDateTime end,
                                                                             Pageable pageable);
}