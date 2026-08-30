package com.academy.project.controller;

import com.academy.project.dto.BookingForm;
import com.academy.project.model.entity.*;
import com.academy.project.model.repository.FlightRepository;
import com.academy.project.model.repository.LuggageOptionRepository;
import com.academy.project.model.repository.PriorityOptionRepository;
import com.academy.project.model.repository.RouteRepository;
import com.academy.project.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/flights/{flightNumber}/book")
public class BookingController {

    private final FlightRepository flightRepository;
    private final LuggageOptionRepository luggageOptionRepository;
    private final PriorityOptionRepository priorityOptionRepository;
    private final BookingService bookingService;
    private final RouteRepository routeRepository;

    @GetMapping
    public String showBookingForm(@PathVariable String flightNumber,
                                  Model model) {

        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        List<LuggageOption> luggageOptions = luggageOptionRepository.findAll();
        List<PriorityOption> priorityOptions = priorityOptionRepository.findAll();

        model.addAttribute("flight", flight);
        model.addAttribute("luggageOptions", luggageOptions);
        model.addAttribute("priorityOptions", priorityOptions);
        model.addAttribute("form", new BookingForm());

        return "booking/form";
    }

    @PostMapping
    public String bookTicket(@PathVariable String flightNumber,
                             @ModelAttribute("form") BookingForm form,
                             Authentication authentication,
                             Model model) {

        String userEmail = authentication.getName();

        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        try {
            Ticket ticket = bookingService.bookTicket(userEmail, flight.getId(), form);
            model.addAttribute("ticket", ticket);
            model.addAttribute("flight", flight);
            return "booking/success";
        } catch(RuntimeException e) {
            model.addAttribute("flight", flight);
            model.addAttribute("luggageOptions", luggageOptionRepository.findAll());
            model.addAttribute("priorityOptions", priorityOptionRepository.findAll());
            model.addAttribute("error", e.getMessage());
            return "booking/form";
        }
    }
}