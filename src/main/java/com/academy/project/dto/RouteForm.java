package com.academy.project.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
public class RouteForm {
    private String routeNumber;
    @NotNull
    private Long departureCityId;
    @NotNull
    private Long arrivalCityId;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime departureTime;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime arrivalTime;
    private Integer flightDurationMinutes;
    private Integer totalSeats;
    @NotNull
    private BigDecimal basePrice;
}
