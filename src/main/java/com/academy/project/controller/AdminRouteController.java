package com.academy.project.controller;

import com.academy.project.dto.RouteForm;
import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import com.academy.project.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/routes")
@RequiredArgsConstructor
public class AdminRouteController {

    private final RouteService routeService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("routes", routeService.findAll());
        return "admin/routes/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("routeForm", new RouteForm());
        return "admin/routes/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Route route = routeService.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Route not found"));

        RouteForm form = new RouteForm();
        form.setRouteNumber(route.getRouteNumber());
        form.setDepartureCity(route.getDepartureCity());
        form.setArrivalCity(route.getArrivalCity());
        form.setDepartureTime(route.getDepartureTime());
        form.setArrivalTime(route.getArrivalTime());
        form.setFlightDurationMinutes(route.getFlightDurationMinutes());
        form.setDaysOfWeek(route.getDaysOfWeek());
        form.setTotalSeats(route.getTotalSeats());
        form.setBasePrice(route.getBasePrice());
        form.setValidFrom(route.getValidFrom());
        form.setValidUntil(route.getValidUntil());

        model.addAttribute("routeForm", form);
        model.addAttribute("routeId", id);
        return "admin/routes/form";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute("routeForm") RouteForm form) {
        Route route = new Route();
        mapFormToRoute(form, route);
        route.setStatus(RouteStatus.ACTIVE);
        routeService.save(route);
        return "redirect:/admin/routes";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @ModelAttribute("routeForm") RouteForm form) {
        Route route = routeService.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Route not found"));
        mapFormToRoute(form, route);
        routeService.save(route);
        return "redirect:/admin/routes";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        routeService.deleteById(id);
        return "redirect:/admin/routes";
    }

    private void mapFormToRoute(RouteForm form, Route route) {
        route.setRouteNumber(form.getRouteNumber());
        route.setDepartureCity(form.getDepartureCity());
        route.setArrivalCity(form.getArrivalCity());
        route.setDepartureTime(form.getDepartureTime());
        route.setArrivalTime(form.getArrivalTime());
        route.setFlightDurationMinutes(form.getFlightDurationMinutes());
        route.setDaysOfWeek(form.getDaysOfWeek());
        route.setTotalSeats(form.getTotalSeats());
        route.setBasePrice(form.getBasePrice());
        route.setValidFrom(form.getValidFrom());
        route.setValidUntil(form.getValidUntil());
    }
}
