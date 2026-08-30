package com.academy.project.controller;

import com.academy.project.dto.RouteForm;
import com.academy.project.model.entity.City;
import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import com.academy.project.model.repository.CityRepository;
import com.academy.project.service.RouteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/routes")
@RequiredArgsConstructor
@Slf4j
public class AdminRouteController {

    private final RouteService routeService;
    private final CityRepository cityRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("routes", routeService.findAll());
        return "admin/routes/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("routeForm", new RouteForm());
        model.addAttribute("cities", cityRepository.findAllByOrderByNameAsc());
        return "admin/routes/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Route route = routeService.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Route not found"));

        RouteForm form = new RouteForm();
        form.setRouteNumber(route.getRouteNumber());
        form.setDepartureCityId(route.getDepartureCity().getId());
        form.setArrivalCityId(route.getArrivalCity().getId());
        form.setTotalSeats(route.getTotalSeats());
        form.setBasePrice(route.getBasePrice());

        model.addAttribute("routeForm", form);
        model.addAttribute("routeId", id);
        model.addAttribute("cities", cityRepository.findAllByOrderByNameAsc());
        return "admin/routes/form";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute("routeForm") RouteForm form) {
        log.info("Admin creating route: routeNumber={}", form.getRouteNumber());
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
        log.warn("Admin deleting route id={}", id);
        routeService.deleteById(id);
        return "redirect:/admin/routes";
    }

    private void mapFormToRoute(RouteForm form, Route route) {
        route.setRouteNumber(form.getRouteNumber());

        City depCity = cityRepository.findById(form.getDepartureCityId())
                .orElseThrow(() -> new IllegalArgumentException("Departure city not found"));
        City arrCity = cityRepository.findById(form.getArrivalCityId())
                .orElseThrow(() -> new IllegalArgumentException("Arrival city not found"));

        route.setDepartureCity(depCity);
        route.setArrivalCity(arrCity);
        route.setTotalSeats(form.getTotalSeats());
        route.setBasePrice(form.getBasePrice());
    }
}
