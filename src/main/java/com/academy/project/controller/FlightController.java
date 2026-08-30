package com.academy.project.controller;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;
import com.academy.project.model.repository.RouteRepository;
import com.academy.project.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/routes/{routeNumber}/flights")
public class FlightController {

    private final FlightService flightService;
    private final RouteRepository routeRepository;

    @GetMapping
    public String listFlights(@PathVariable String  routeNumber,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "8") int size,
                              Model model) {
        Route route = routeRepository.findByRouteNumber(routeNumber)
                .orElseThrow(() -> new IllegalArgumentException("Route not found with number: " + routeNumber));

        Pageable pageable = PageRequest.of(page, size);
        Page<Flight> flights;
        if (date != null) {
            flights = flightService.findFlightsByRouteAndDate(route.getId(), date, pageable);
        } else {
            flights = flightService.findUpcomingByRoute(route.getId(), pageable);
        }

        model.addAttribute("route", route);
        model.addAttribute("flights", flights);
        model.addAttribute("selectedDate", date);

        return "flights/list";
    }
}
