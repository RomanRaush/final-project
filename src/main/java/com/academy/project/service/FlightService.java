package com.academy.project.service;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface FlightService {
    List<Flight> findUpcomingByRoute(Long routeId);
    Flight createSingleFlight(Route route, LocalDate date, LocalTime departureTime, LocalTime arrivalTime);
    List<Flight> createFlightSeries(Route route, LocalDate startDate, LocalDate endDate,
                                    List<DayOfWeek> days, LocalTime departureTime, LocalTime arrivalTime);
    List<Flight> findFlightsByRouteAndDate(Long routeId, LocalDate date);
    Page<Flight> findUpcomingByRoute(Long routeId, Pageable pageable);
    Page<Flight> findFlightsByRouteAndDate(Long routeId, LocalDate date, Pageable pageable);
}
