package com.academy.project.service;

import com.academy.project.dto.TicketDto;

import java.util.List;

public interface TicketService {
    List<TicketDto> findTicketsForCurrentUser(String userEmail);
}
