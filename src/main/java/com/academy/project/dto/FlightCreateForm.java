package com.academy.project.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class FlightCreateForm {
    private Long routeId;
    private String creationType;   // "SINGLE" or "SERIES"
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate singleDate;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime singleDepartureTime;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime singleArrivalTime;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate seriesStartDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate seriesEndDate;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime seriesDepartureTime;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime seriesArrivalTime;
    private List<DayOfWeek> daysOfWeek;
}