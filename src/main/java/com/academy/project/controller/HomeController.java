package com.academy.project.controller;

import com.academy.project.model.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CityRepository cityRepository;

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (authority.getAuthority().equals("ROLE_ADMIN")) {
                return "redirect:/admin/dashboard";
            }
        }
        model.addAttribute("cities", cityRepository.findAllByOrderByNameAsc());
        model.addAttribute("searchForm", new com.academy.project.dto.FlightSearchForm());
        return "index";
    }
}
