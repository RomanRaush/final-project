package com.academy.project.service.impl;

import com.academy.project.dto.BookingForm;
import com.academy.project.exception.DuplicateBookingException;
import com.academy.project.exception.NoSeatsAvailableException;
import com.academy.project.model.entity.*;
import com.academy.project.model.entity.enums.Role;
import com.academy.project.model.entity.enums.TicketStatus;
import com.academy.project.model.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private LuggageOptionRepository luggageOptionRepository;
    @Mock
    private PriorityOptionRepository priorityOptionRepository;
    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User user;
    private Route route;
    private Flight flight;
    private BookingForm bookingForm;
    private LuggageOption luggageOption;
    private PriorityOption priorityOption;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1l)
                .email("ivan@test.com")
                .passwordHash("passwordHash")
                .role(Role.CLIENT)
                .build();

        route = Route.builder()
                .id(1l)
                .routeNumber("MSK-IST")
                .totalSeats(10)
                .basePrice(new BigDecimal("99.99"))
                .build();

        flight = Flight.builder()
                .id(1L)
                .route(route)
                .flightNumber("MSK-IST-ABC123")
                .departureTime(LocalDateTime.now().plusDays(30))
                .currentPrice(new BigDecimal("1500.00"))
                .occupiedSeats(5)
                .build();

        luggageOption = LuggageOption.builder()
                .id(1L)
                .name("1 piece 23kg")
                .extraCost(new BigDecimal("25.00"))
                .build();

        priorityOption = PriorityOption.builder()
                .id(1L)
                .name("Priority")
                .extraCost(new BigDecimal("15.00"))
                .build();

        bookingForm = new BookingForm();
        bookingForm.setLuggageOptionId(1L);
        bookingForm.setPriorityOptionId(1L);
    }

    @Test
    void bookTicket_ShouldCreateTicket_WhenAllChecksPass() {
        when(userRepository.findByEmail("ivan@test.com")).thenReturn(Optional.of(user));
        when(flightRepository.findById(1l)).thenReturn(Optional.of(flight));
        when(ticketRepository.existsByUserIdAndFlightIdAndStatusIn(anyLong(),anyLong(),anyList())).thenReturn(false);
        when(luggageOptionRepository.findById(1l)).thenReturn(Optional.of(luggageOption));
        when(priorityOptionRepository.findById(1l)).thenReturn(Optional.of(priorityOption));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocationOnMock -> {
            Ticket ticket = invocationOnMock.getArgument(0);
            ticket.setId(1l);
            return ticket;
        });
        when(flightRepository.save(any(Flight.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        Ticket result = bookingService.bookTicket("ivan@test.com", 1l, bookingForm);

        assertNotNull(result);
        assertEquals(1l, result.getId());
        assertEquals(TicketStatus.BOOKED, result.getStatus());
        assertEquals(0, new BigDecimal("1540.00").compareTo(result.getFinalPrice()));
        assertEquals(6, flight.getOccupiedSeats());

        verify(ticketRepository).save(any(Ticket.class));
        verify(flightRepository).save(flight);
    }

    @Test
    void bookTicket_ShouldThrowException_WhenNoSeatsAvailable() {

        flight.setOccupiedSeats(10);

        when(userRepository.findByEmail("ivan@test.com")).thenReturn(Optional.of(user));
        when(flightRepository.findById(1l)).thenReturn(Optional.of(flight));

        assertThrows(NoSeatsAvailableException.class,
                () -> bookingService.bookTicket("ivan@test.com", 1l, bookingForm));

        verify(ticketRepository, never()).save(any());
        verify(flightRepository, never()).save(any());
    }

    @Test
    void bookTicket_ShouldThrowException_WhenDuplicateBooking() {

        when(userRepository.findByEmail("ivan@test.com")).thenReturn(Optional.of(user));
        when(flightRepository.findById(1l)).thenReturn(Optional.of(flight));
        when(ticketRepository.existsByUserIdAndFlightIdAndStatusIn(anyLong(),anyLong(),anyList())).thenReturn(true);

        assertThrows(DuplicateBookingException.class,
                () -> bookingService.bookTicket("ivan@test.com", 1l, bookingForm));

        verify(ticketRepository, never()).save(any());
        verify(flightRepository, never()).save(any());
    }

    @Test
    void bookTicket_ShouldApplyDynamicMultipliers_WhenHighOccupancyAndCloseDate() {

        flight.setOccupiedSeats(8);
        flight.setDepartureTime(LocalDateTime.now().plusDays(2));

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(ticketRepository.existsByUserIdAndFlightIdAndStatusIn(anyLong(), anyLong(), anyList()))
                .thenReturn(false);
        when(luggageOptionRepository.findById(1L)).thenReturn(Optional.of(luggageOption));
        when(priorityOptionRepository.findById(1L)).thenReturn(Optional.of(priorityOption));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> {
            Ticket t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });
        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> inv.getArgument(0));

        Ticket result = bookingService.bookTicket("test@example.com", 1L, bookingForm);

        BigDecimal expected = new BigDecimal("1500.00")
                .multiply(new BigDecimal("1.50"))
                .multiply(new BigDecimal("1.30"))
                .add(luggageOption.getExtraCost())
                .add(priorityOption.getExtraCost());

        assertEquals(0, expected.compareTo(result.getFinalPrice()));
    }
}