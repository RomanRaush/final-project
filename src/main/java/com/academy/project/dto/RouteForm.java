package com.academy.project.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class RouteForm {
    private String routeNumber;
    private String departureCity;
    private String arrivalCity;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime departureTime;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime arrivalTime;
    private Integer flightDurationMinutes;
    private String daysOfWeek;
    private Integer totalSeats;
    private BigDecimal basePrice;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validUntil;
}
