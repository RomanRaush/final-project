package com.academy.project.controller;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;
import com.academy.project.model.repository.RouteRepository;
import com.academy.project.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/routes/{routeNumber}/flights")
public class FlightController {

    private final FlightService flightService;
    private final RouteRepository routeRepository;

    @GetMapping
    public String listFlights(@PathVariable String  routeNumber, Model model) {
        Route route = routeRepository.findByRouteNumber(routeNumber)
                .orElseThrow(() -> new IllegalArgumentException("Route not found with number: " + routeNumber));

        List<Flight> flights = flightService.findUpcomingByRoute(route.getId());

        model.addAttribute("route", route);
        model.addAttribute("flights", flights);

        return "flights/list";
    }
}
