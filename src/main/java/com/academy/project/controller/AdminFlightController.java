package com.academy.project.controller;

import com.academy.project.dto.FlightCreateForm;
import com.academy.project.model.entity.Route;
import com.academy.project.service.FlightService;
import com.academy.project.service.RouteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/flights")
@RequiredArgsConstructor
@Slf4j
public class AdminFlightController {
    private final RouteService routeService;
    private final FlightService flightService;

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("routes", routeService.findAllActive());
        model.addAttribute("form", new FlightCreateForm());
        return "admin/flights/create";
    }

    @PostMapping("/create")
    public String createFlights(@ModelAttribute("form") FlightCreateForm form, Model model) {
        log.info("Admin generating flights: routeId={}, type={}", form.getRouteId(), form.getCreationType());
        try {
            Route route = routeService.findById(form.getRouteId())
                    .orElseThrow(() -> new IllegalArgumentException("Route not found"));

            if ("SINGLE".equals(form.getCreationType())) {
                flightService.createSingleFlight(
                        route,
                        form.getSingleDate(),
                        form.getSingleDepartureTime(),
                        form.getSingleArrivalTime()
                );
            } else if ("SERIES".equals(form.getCreationType())) {
                flightService.createFlightSeries(
                        route,
                        form.getSeriesStartDate(),
                        form.getSeriesEndDate(),
                        form.getDaysOfWeek(),
                        form.getSeriesDepartureTime(),
                        form.getSeriesArrivalTime()
                );
            }
            return "redirect:/admin/dashboard";
        } catch (RuntimeException e) {
            log.error("Flight generation failed: {}", e.getMessage());
            model.addAttribute("routes", routeService.findAllActive());
            model.addAttribute("error", e.getMessage());
            return "admin/flights/create";
        }
    }
}
