package com.academy.project.service.impl;

import com.academy.project.dto.TicketDto;
import com.academy.project.model.entity.*;
import com.academy.project.model.entity.enums.Role;
import com.academy.project.model.entity.enums.TicketStatus;
import com.academy.project.model.repository.TicketRepository;
import com.academy.project.model.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TicketServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private TicketRepository ticketRepository;
    @InjectMocks
    private TicketServiceImpl ticketService;

    private User user;
    private Route route;
    private Flight flight;
    private Ticket ticket1;
    private Ticket ticket2;

    @BeforeEach
    void setUp() {
        City moscow = City.builder().id(1L).name("Moscow").build();
        City istanbul = City.builder().id(2L).name("Istanbul").build();

        user = User.builder()
                .id(1L)
                .email("ivan@test.com")
                .passwordHash("passwordHash")
                .role(Role.CLIENT)
                .build();

        route = Route.builder()
                .id(1L)
                .routeNumber("MSK-IST")
                .departureCity(moscow)
                .arrivalCity(istanbul)
                .totalSeats(10)
                .build();

        flight = Flight.builder()
                .id(1L)
                .route(route)
                .flightNumber("MSK-IST-ABC123")
                .departureTime(LocalDateTime.now().plusDays(1))
                .currentPrice(new BigDecimal("1500.00"))
                .occupiedSeats(3)
                .build();

        ticket1 = Ticket.builder()
                .id(1L)
                .user(user)
                .flight(flight)
                .finalPrice(new BigDecimal("1540.00"))
                .status(TicketStatus.BOOKED)
                .bookingTime(LocalDateTime.now().minusHours(1))
                .build();

        ticket2 = Ticket.builder()
                .id(2L)
                .user(user)
                .flight(flight)
                .finalPrice(new BigDecimal("1525.00"))
                .status(TicketStatus.PAID)
                .bookingTime(LocalDateTime.now().minusDays(1))
                .build();
    }

    @Test
    void findTicketsForCurrentUser_ShouldReturnTicketDto_WhenTicketsExist() {

        when(userRepository.findByEmail("ivan@test.com")).thenReturn(Optional.of(user));
        when(ticketRepository.findByUserIdOrderByBookingTimeDesc(1L)).thenReturn(Arrays.asList(ticket1, ticket2));

        List<TicketDto> result = ticketService.findTicketsForCurrentUser("ivan@test.com");

        assertNotNull(result);
        assertEquals(2, result.size());

        TicketDto first = result.get(0);
        assertEquals(1L, first.getId());
        assertEquals("MSK-IST-ABC123", first.getFlightNumber());
        assertEquals("Moscow", first.getDepartureCity());
        assertEquals("Istanbul", first.getArrivalCity());
        assertEquals(TicketStatus.BOOKED, first.getStatus());
        assertEquals(0, new BigDecimal("1540.00").compareTo(first.getFinalPrice()));

        TicketDto second = result.get(1);
        assertEquals(2L, second.getId());
        assertEquals(TicketStatus.PAID, second.getStatus());

        verify(userRepository).findByEmail("ivan@test.com");
        verify(ticketRepository).findByUserIdOrderByBookingTimeDesc(1L);
    }

    @Test
    void findTicketsForCurrentUser_ShouldReturnEmptyList_WhenNoTickets() {

        when(userRepository.findByEmail("ivan@test.com")).thenReturn(Optional.of(user));
        when(ticketRepository.findByUserIdOrderByBookingTimeDesc(1l)).thenReturn(new ArrayList<>());

        List<TicketDto> result = ticketService.findTicketsForCurrentUser("ivan@test.com");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository).findByEmail("ivan@test.com");
        verify(ticketRepository).findByUserIdOrderByBookingTimeDesc(1l);
    }

    @Test
    void findTicketsForCurrentUser_ShouldThrowException_WhenUserNotFound() {

        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        try {
            ticketService.findTicketsForCurrentUser("notfound@example.com");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }

        verify(userRepository).findByEmail("notfound@example.com");
        verifyNoInteractions(ticketRepository);
    }
}