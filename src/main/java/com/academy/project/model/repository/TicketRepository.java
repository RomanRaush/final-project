package com.academy.project.model.repository;

import com.academy.project.model.entity.Ticket;
import com.academy.project.model.entity.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    boolean existsByUserIdAndFlightIdAndStatusIn(Long userId, Long flightId, List<TicketStatus> statuses);
    List<Ticket> findByUserIdOrderByBookingTimeDesc(Long userId);
}
