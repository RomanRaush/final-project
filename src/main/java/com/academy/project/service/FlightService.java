package com.academy.project.service;

import com.academy.project.model.entity.Flight;

import java.util.List;

public interface FlightService {
    List<Flight> findUpcomingByRoure(Long routeId);
}
