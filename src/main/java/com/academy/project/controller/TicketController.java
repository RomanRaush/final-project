package com.academy.project.controller;

import com.academy.project.dto.TicketDto;
import com.academy.project.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/my-tickets")
    public String myTickets(Authentication authentication, Model model) {
        String userEmail = authentication.getName();
        List<TicketDto> ticketDtos = ticketService.findTicketsForCurrentUser(userEmail);
        model.addAttribute("tickets", ticketDtos);
        return "tickets/list";
    }
}
