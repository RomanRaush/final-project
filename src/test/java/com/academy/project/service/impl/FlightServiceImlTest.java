package com.academy.project.service.impl;

import com.academy.project.model.entity.City;
import com.academy.project.model.entity.Flight;
import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.FlightStatus;
import com.academy.project.model.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FlightServiceImlTest {

    @Mock
    private FlightRepository flightRepository;
    @InjectMocks
    private FlightServiceImpl flightService;

    private Route route;
    private Flight futureFlight;


    @BeforeEach
    void setUp() {
        City moscow = City.builder().id(1L).name("Moscow").build();
        City istanbul = City.builder().id(2L).name("Istanbul").build();

        route = Route.builder()
                .id(1L)
                .routeNumber("MSK-IST")
                .departureCity(moscow)
                .arrivalCity(istanbul)
                .totalSeats(150)
                .basePrice(new BigDecimal("99.99"))
                .build();

        futureFlight = Flight.builder()
                .id(1L)
                .route(route)
                .flightNumber("MSK-IST-ABC123")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .currentPrice(new BigDecimal("1500.00"))
                .occupiedSeats(0)
                .build();
    }

    @Test
    void findUpcomingByRoute_ShouldReturnFutureFlights_WhenExist() {

        List<Flight> expected = new ArrayList<>();
        expected.add(futureFlight);

        when(flightRepository
                .findByRouteIdAndDepartureTimeAfterOrderByDepartureTimeAsc(eq(1L),any(LocalDateTime.class)))
                .thenReturn(expected);

        List<Flight> result = flightService.findUpcomingByRoute(1l);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(futureFlight, result.get(0));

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

    @Test
    void createSingleFlight_ShouldCreateFlight_WhenNotExists() {

        LocalDate date = LocalDate.of(2026, 8, 20);
        LocalTime depTime = LocalTime.of(8, 0);
        LocalTime arrTime = LocalTime.of(11, 30);
        LocalDateTime expectedDeparture = LocalDateTime.of(date, depTime);
        LocalDateTime expectedArrival = LocalDateTime.of(date, arrTime);

        when(flightRepository.existsByRouteIdAndDepartureTime(1L, expectedDeparture)).thenReturn(false);
        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> {
            Flight f = inv.getArgument(0);
            f.setId(10L);
            return f;
        });

        Flight created = flightService.createSingleFlight(route, date, depTime, arrTime);

        assertNotNull(created);
        assertEquals(10L, created.getId());
        assertEquals(expectedDeparture, created.getDepartureTime());
        assertEquals(expectedArrival, created.getArrivalTime());
        assertEquals(0, new BigDecimal("99.99").compareTo(created.getCurrentPrice()));
        assertEquals(0, created.getOccupiedSeats());
        assertEquals(FlightStatus.SCHEDULED, created.getStatus());
        assertEquals(route, created.getRoute());
        assertNotNull(created.getFlightNumber());


        verify(flightRepository).existsByRouteIdAndDepartureTime(1L, expectedDeparture);
        verify(flightRepository).save(any(Flight.class));
    }

    @Test
    void createSingleFlight_ShouldThrowException_WhenFlightAlreadyExists() {
        LocalDate date = LocalDate.of(2026, 8, 20);
        LocalTime depTime = LocalTime.of(8, 0);
        LocalDateTime departure = LocalDateTime.of(date, depTime);

        when(flightRepository.existsByRouteIdAndDepartureTime(1L, departure)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> flightService.createSingleFlight(route, date, depTime, LocalTime.of(11, 30)));

        verify(flightRepository, never()).save(any());
    }

    @Test
    void createFlightSeries_ShouldCreateFlightsForSelectedDays() {
        LocalDate start = LocalDate.of(2026, 8, 17); // Monday
        LocalDate end = LocalDate.of(2026, 8, 23);   // Sunday
        List<DayOfWeek> days = Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);

        LocalTime depTime = LocalTime.of(8, 0);
        LocalTime arrTime = LocalTime.of(11, 30);

        LocalDateTime dep1 = LocalDateTime.of(start, depTime);
        LocalDateTime dep2 = LocalDateTime.of(start.plusDays(2), depTime);
        LocalDateTime dep3 = LocalDateTime.of(start.plusDays(4), depTime);

        when(flightRepository.existsByRouteIdAndDepartureTime(1L, dep1)).thenReturn(false);
        when(flightRepository.existsByRouteIdAndDepartureTime(1L, dep2)).thenReturn(false);
        when(flightRepository.existsByRouteIdAndDepartureTime(1L, dep3)).thenReturn(false);
        when(flightRepository.save(any(Flight.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Flight> created = flightService.createFlightSeries(route, start, end, days, depTime, arrTime);

        assertNotNull(created);
        assertEquals(3, created.size());
        assertEquals(dep1, created.get(0).getDepartureTime());
        assertEquals(dep2, created.get(1).getDepartureTime());
        assertEquals(dep3, created.get(2).getDepartureTime());

        verify(flightRepository, times(3)).save(any(Flight.class));
    }

    @Test
    void createFlightSeries_ShouldSkipDuplicateFlights() {
        LocalDate start = LocalDate.of(2026, 8, 17); // Monday
        LocalDate end = LocalDate.of(2026, 8, 18);   // Tuesday (only Monday selected)
        List<DayOfWeek> days = Arrays.asList(DayOfWeek.MONDAY);

        LocalTime depTime = LocalTime.of(8, 0);
        LocalTime arrTime = LocalTime.of(11, 30);

        LocalDateTime dep1 = LocalDateTime.of(start, LocalTime.of(8, 0));

        when(flightRepository.existsByRouteIdAndDepartureTime(1L, dep1)).thenReturn(true);

        List<Flight> created = flightService.createFlightSeries(route, start, end, days, depTime, arrTime);

        assertNotNull(created);
        assertTrue(created.isEmpty()); // ни один рейс не создан, так как дубликат

        verify(flightRepository, never()).save(any());
    }
}