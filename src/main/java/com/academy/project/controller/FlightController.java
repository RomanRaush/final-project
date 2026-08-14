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
@RequestMapping("/routes/{routeId}/flights")
public class FlightController {

    private final FlightService flightService;
    private final RouteRepository routeRepository;

    @GetMapping
    public String listFlights(@PathVariable Long routeId, Model model) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("Route not found with Id: " + routeId));

        List<Flight> flights = flightService.findUpcomingByRoure(routeId);

        model.addAttribute("route", route);
        model.addAttribute("flights", flights);

        return "flights/list";
    }
}
