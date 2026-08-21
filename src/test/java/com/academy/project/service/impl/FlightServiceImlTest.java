package com.academy.project.service.impl;

import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;
import com.academy.project.model.repository.FlightRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FlightServiceImlTest {

    @Mock
    private FlightRepository flightRepository;
    @InjectMocks
    private FlightServiceImpl flightService;

    @Test
    void findUpcomingByRoute_ShouldReturnFutureFlights_WhenExist() {
        Route route = Route.builder().id(1l).build();
        Flight flight = Flight.builder()
                .route(route)
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .currentPrice(new BigDecimal("1500.00"))
                .build();

        List<Flight> expected = new ArrayList<>();
        expected.add(flight);

        when(flightRepository
                .findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(anyLong(),any(LocalDateTime.class)))
                .thenReturn(expected);

        List<Flight> result = flightService.findUpcomingByRoute(1l);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(flight, result.get(0));

        verify(flightRepository)
                .findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(eq(1l), any(LocalDateTime.class));
    }

    @Test
    void findUpcomingByRoute_ShouldReturnEmptyList_WhenNoFlight() {

        when(flightRepository
                .findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(anyLong(), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());

        List<Flight> result = flightService.findUpcomingByRoute(2l);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(flightRepository)
                .findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(eq(2l), any(LocalDateTime.class));
    }
}
