package com.academy.project.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Data
public class FlightCreateForm {
    private Long routeId;
    private String creationType;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate singleDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate seriesStartDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate seriesEndDate;
    private List<DayOfWeek> daysOfWeek;
}
