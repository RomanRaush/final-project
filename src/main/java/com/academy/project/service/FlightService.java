package com.academy.project.service;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

public interface FlightService {
    List<Flight> findUpcomingByRoute(Long routeId);
    Flight createSingleFlight(Route route, LocalDate date);
    List<Flight> createFlightSeries(Route route, LocalDate startDate, LocalDate endDate, List<DayOfWeek> days);
}
