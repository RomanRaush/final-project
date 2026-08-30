package com.academy.project.service.impl;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.FlightStatus;
import com.academy.project.model.repository.FlightRepository;
import com.academy.project.service.FlightService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlightServiceImpl implements FlightService {

    private final FlightRepository flightRepository;

    @Override
    public List<Flight> findUpcomingByRoute(Long routeId) {
        log.debug("Finding upcoming flights for route id={}", routeId);
        LocalDateTime now = LocalDateTime.now();
        return flightRepository.findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(routeId, now);
    }

    @Override
    @Transactional
    public Flight createSingleFlight(Route route, LocalDate date, LocalTime departureTime, LocalTime arrivalTime) {
        log.info("Creating single flight for route {} on date {}", route.getRouteNumber(), date);
        LocalDateTime departure = LocalDateTime.of(date, departureTime);
        if (flightRepository.existsByRouteIdAndDepartureTime(route.getId(), departure)) {
            throw new IllegalArgumentException("Flight already exists for this route and date");
        }

        Flight flight = Flight.builder()
                .flightNumber(generateFlightNumber(route))
                .route(route)
                .departureTime(departure)
                .arrivalTime(LocalDateTime.of(date, arrivalTime))
                .currentPrice(route.getBasePrice())
                .status(FlightStatus.SCHEDULED)
                .occupiedSeats(0)
                .build();

        Flight saved = flightRepository.save(flight);
        log.info("Flight created: id={}, flightNumber={}", saved.getId(), saved.getFlightNumber());
        return saved;
    }

    @Override
    public List<Flight> createFlightSeries(Route route, LocalDate startDate, LocalDate endDate,
                                           List<DayOfWeek> days, LocalTime departureTime, LocalTime arrivalTime) {
        log.info("Creating flight series for route {} from {} to {}", route.getRouteNumber(), startDate, endDate);
        List<Flight> created = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            if (days.contains(current.getDayOfWeek())) {
                LocalDateTime departure = LocalDateTime.of(current, departureTime);
                if (!flightRepository.existsByRouteIdAndDepartureTime(route.getId(), departure)) {
                    Flight flight = Flight.builder()
                            .flightNumber(generateFlightNumber(route))
                            .route(route)
                            .departureTime(departure)
                            .arrivalTime(LocalDateTime.of(current, arrivalTime))
                            .currentPrice(route.getBasePrice())
                            .status(FlightStatus.SCHEDULED)
                            .occupiedSeats(0)
                            .build();
                    created.add(flightRepository.save(flight));
                }
            }
            current = current.plusDays(1);
        }
        log.info("Created {} flights", created.size());
        return created;
    }

    @Override
    public List<Flight> findFlightsByRouteAndDate(Long routeId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        return flightRepository.findByRouteIdAndDepartureTimeBetweenOrderByDepartureTimeAsc(routeId, start, end);
    }

    @Override
    public Page<Flight> findUpcomingByRoute(Long routeId, Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        return flightRepository.findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(routeId, now, pageable);
    }

    @Override
    public Page<Flight> findFlightsByRouteAndDate(Long routeId, LocalDate date, Pageable pageable) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        return flightRepository.findByRouteIdAndDepartureTimeBetweenOrderByDepartureTimeAsc(routeId, start, end, pageable);
    }

    private String generateFlightNumber(Route route) {
        return route.getRouteNumber() + UUID.randomUUID().toString().substring(0,6).toUpperCase();
    }
}
