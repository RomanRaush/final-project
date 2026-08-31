package com.academy.project.service.impl;

import com.academy.project.dto.BookingForm;
import com.academy.project.exception.DuplicateBookingException;
import com.academy.project.exception.NoSeatsAvailableException;
import com.academy.project.model.entity.*;
import com.academy.project.model.entity.enums.TicketStatus;
import com.academy.project.model.repository.*;
import com.academy.project.service.BookingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final UserRepository userRepository;
    private final FlightRepository flightRepository;
    private final LuggageOptionRepository luggageOptionRepository;
    private final PriorityOptionRepository priorityOptionRepository;
    private final TicketRepository ticketRepository;

    @Override
    @Transactional
    public Ticket bookTicket(String userEmail, Long flightId, BookingForm form) {
        log.info("Booking ticket: user={}, flightId={}", userEmail, flightId);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        int totalSeats = flight.getRoute().getTotalSeats();

        if (flight.getOccupiedSeats() >= totalSeats) {
            log.warn("No seats available for flight id={}", flightId);
            throw new NoSeatsAvailableException("No seats available for this flight");
        }

        boolean alreadyBooked = ticketRepository.existsByUserIdAndFlightIdAndStatusIn(
                        user.getId(),
                        flightId,
                        List.of(TicketStatus.BOOKED, TicketStatus.PAID)
                );

        if (alreadyBooked) {
            throw new DuplicateBookingException("You already have a booking for this flight");
        }

        // Dynamic pricing
        BigDecimal basePrice = flight.getCurrentPrice();

        double occupancyRate = (double) flight.getOccupiedSeats() / totalSeats;
        BigDecimal occupancyMultiplier = BigDecimal.ONE;
        if (occupancyRate >= 0.8) {
            occupancyMultiplier = new BigDecimal("1.50");
            log.debug("High occupancy ({}), applying multiplier 1.5", occupancyRate);
        } else if (occupancyRate >= 0.6) {
            occupancyMultiplier = new BigDecimal("1.25");
            log.debug("Medium occupancy ({}), applying multiplier 1.25", occupancyRate);
        }

        long daysBefore = ChronoUnit.DAYS.between(LocalDate.now(), flight.getDepartureTime().toLocalDate());
        BigDecimal dateMultiplier = BigDecimal.ONE;
        if (daysBefore <= 3) {
            dateMultiplier = new BigDecimal("1.30");
            log.debug("Less than 3 days before departure ({}), applying multiplier 1.3", daysBefore);
        } else if (daysBefore <= 7) {
            dateMultiplier = new BigDecimal("1.15");
            log.debug("Less than 7 days before departure ({}), applying multiplier 1.15", daysBefore);
        }

        BigDecimal dynamicPrice = basePrice.multiply(occupancyMultiplier).multiply(dateMultiplier);

        LuggageOption luggageOption = null;
        if (form.getLuggageOptionId() != null) {
            luggageOption = luggageOptionRepository.findById(form.getLuggageOptionId())
                    .orElseThrow(() -> new IllegalArgumentException("Luggage option not found"));
        }

        PriorityOption priorityOption = null;
        if (form.getPriorityOptionId() != null) {
            priorityOption = priorityOptionRepository.findById(form.getPriorityOptionId())
                    .orElseThrow(() -> new IllegalArgumentException("Priority option not found"));
        }

        BigDecimal totalPrice = dynamicPrice;

        if (luggageOption != null) {
            totalPrice = totalPrice.add(luggageOption.getExtraCost());
        }

        if (priorityOption != null) {
            totalPrice = totalPrice.add(priorityOption.getExtraCost());
        }

        log.info("Dynamic price calculated: base={}, occupancyMult={}, dateMult={}, final={}",
                basePrice, occupancyMultiplier, dateMultiplier, totalPrice);

        Ticket ticket = Ticket.builder()
                .user(user)
                .flight(flight)
                .luggageOption(luggageOption)
                .priorityOption(priorityOption)
                .finalPrice(totalPrice)
                .status(TicketStatus.BOOKED)
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);

        flight.setOccupiedSeats(flight.getOccupiedSeats() + 1);
        flightRepository.save(flight);

        log.info("Ticket booked successfully: ticketId={}, flightNumber={}, price={}",
                savedTicket.getId(), flight.getFlightNumber(), totalPrice);

        return savedTicket;
    }
}