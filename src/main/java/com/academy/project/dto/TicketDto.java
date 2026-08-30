package com.academy.project.dto;

import com.academy.project.model.entity.City;
import com.academy.project.model.entity.enums.TicketStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TicketDto {
    private Long id;
    private String flightNumber;
    private String departureCity;
    private String arrivalCity;
    private LocalDateTime departureTime;
    private BigDecimal finalPrice;
    private TicketStatus status;
    private LocalDateTime bookingTime;
}
