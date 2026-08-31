package com.academy.project.model.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Projection for search results to avoid loading full entities. */
public interface FlightSearchProjection {
    String getFlightNumber();
    LocalDateTime getDepartureTime();
    LocalDateTime getArrivalTime();
    BigDecimal getCurrentPrice();
    String getDepartureCityName();
    String getArrivalCityName();
}