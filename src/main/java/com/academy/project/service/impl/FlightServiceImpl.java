package com.academy.project.service.impl;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.repository.FlightRepository;
import com.academy.project.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    @Override
    public List<Flight> findUpcomingByRoure(Long routeId) {
        LocalDateTime now = LocalDateTime.now();
        return flightRepository.findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(routeId, now);
    }
}
