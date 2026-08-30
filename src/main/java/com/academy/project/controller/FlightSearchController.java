package com.academy.project.controller;

import com.academy.project.dto.FlightSearchForm;
import com.academy.project.dto.FlightSearchProjection;
import com.academy.project.model.entity.City;
import com.academy.project.model.repository.CityRepository;
import com.academy.project.service.FlightSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class FlightSearchController {

    private final FlightSearchService flightSearchService;
    private final CityRepository cityRepository;

    // Показ формы поиска
    @GetMapping("/flights/search")
    public String showSearchForm(Model model) {
        model.addAttribute("cities", cityRepository.findAllByOrderByNameAsc());
        model.addAttribute("form", new FlightSearchForm());
        return "flights/search";
    }

    // Результаты поиска
    @GetMapping("/flights/search/results")
    public String searchResults(
            @ModelAttribute("form") FlightSearchForm form,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            Model model
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FlightSearchProjection> results = flightSearchService.search(form, pageable);

        // Загружаем города по id и передаём их названия
        City departureCity = cityRepository.findById(form.getDepartureCityId()).orElse(null);
        City arrivalCity = cityRepository.findById(form.getArrivalCityId()).orElse(null);

        model.addAttribute("results", results);
        model.addAttribute("form", form);
        model.addAttribute("departureCityName", departureCity != null ? departureCity.getName() : "Unknown");
        model.addAttribute("arrivalCityName", arrivalCity != null ? arrivalCity.getName() : "Unknown");

        return "flights/search-results";
    }
}