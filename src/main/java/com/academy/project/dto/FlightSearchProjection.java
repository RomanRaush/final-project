package com.academy.project.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface FlightSearchProjection {
    String getFlightNumber();
    LocalDateTime getDepartureTime();
    LocalDateTime getArrivalTime();
    BigDecimal getCurrentPrice();
    String getDepartureCityName();
    String getArrivalCityName();
}
