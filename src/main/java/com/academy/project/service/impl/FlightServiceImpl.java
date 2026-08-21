package com.academy.project.service.impl;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.FlightStatus;
import com.academy.project.model.repository.FlightRepository;
import com.academy.project.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    @Override
    public List<Flight> findUpcomingByRoute(Long routeId) {
        LocalDateTime now = LocalDateTime.now();
        return flightRepository.findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(routeId, now);
    }

    @Override
    @Transactional
    public Flight createSingleFlight(Route route, LocalDate date) {
        LocalDateTime departure = LocalDateTime.of(date, route.getDepartureTime());
        if (flightRepository.existsByRouteIdAndDepartureTime(route.getId(), departure)) {
            throw new IllegalArgumentException("Flight already exists for this route and date");
        }
        Flight flight = Flight.builder()
                .route(route)
                .departureTime(departure)
                .arrivalTime(LocalDateTime.of(date, route.getArrivalTime()))
                .currentPrice(route.getBasePrice())
                .status(FlightStatus.SCHEDULED)
                .occupiedSeats(0)
                .build();
        return flightRepository.save(flight);
    }

    @Override
    public List<Flight> createFlightSeries(Route route, LocalDate startDate, LocalDate endDate, List<DayOfWeek> days) {
        List<Flight> created = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            if (days.contains(current.getDayOfWeek())) {
                LocalDateTime departure = LocalDateTime.of(current, route.getDepartureTime());
                if (!flightRepository.existsByRouteIdAndDepartureTime(route.getId(), departure)) {
                    Flight flight = Flight.builder()
                            .route(route)
                            .departureTime(departure)
                            .arrivalTime(LocalDateTime.of(current, route.getArrivalTime()))
                            .currentPrice(route.getBasePrice())
                            .status(FlightStatus.SCHEDULED)
                            .occupiedSeats(0)
                            .build();
                    created.add(flightRepository.save(flight));
                }
            }
            current = current.plusDays(1);
        }
        return created;
    }
}
