package com.academy.project.service.impl;

import com.academy.project.dto.TicketDto;
import com.academy.project.model.entity.Ticket;
import com.academy.project.model.entity.User;
import com.academy.project.model.repository.TicketRepository;
import com.academy.project.model.repository.UserRepository;
import com.academy.project.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TicketDto> findTicketsForCurrentUser(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(()-> new IllegalArgumentException("User not found with email: " + userEmail));

        List<Ticket> tickets = ticketRepository.findByUserIdOrderByBookingTimeDesc(user.getId());

        List<TicketDto> result = new ArrayList<>();

        for (Ticket ticket : tickets) {
            TicketDto ticketDto = new TicketDto();
            ticketDto.setId(ticket.getId());
            ticketDto.setDepartureCity(ticket.getFlight().getRoute().getDepartureCity());
            ticketDto.setArrivalCity(ticket.getFlight().getRoute().getArrivalCity());
            ticketDto.setDepartureTime(ticket.getFlight().getDepartureTime());
            ticketDto.setFinalPrice(ticket.getFinalPrice());
            ticketDto.setStatus(ticket.getStatus());
            ticketDto.setBookingTime(ticket.getBookingTime());
            result.add(ticketDto);
        }

        return result;
    }
}
