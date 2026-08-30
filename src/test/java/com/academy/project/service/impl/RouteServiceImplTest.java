package com.academy.project.service.impl;

import com.academy.project.model.entity.City;
import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import com.academy.project.model.repository.RouteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RouteServiceImplTest {

    @Mock
    private RouteRepository routeRepository;
    @InjectMocks
    private RouteServiceImpl routeService;

    private City createCity(Long id, String name) {
        return City.builder().id(id).name(name).build();
    }

    private Route createRoute(Long id, String number, City from, City to) {
        return Route.builder()
                .id(id)
                .routeNumber(number)
                .departureCity(from)
                .arrivalCity(to)
                .totalSeats(150)
                .basePrice(new java.math.BigDecimal("99.99"))
                .status(RouteStatus.ACTIVE)
                .build();
    }

    @Test
    void findAllActive_ShouldReturnActiveRoutes_WhenExist() {

        City moscow = createCity(1L, "Moscow");
        City istanbul = createCity(2L, "Istanbul");
        Route activeRoute = createRoute(1L, "MSK-IST", moscow, istanbul);

        List<Route> expected = new ArrayList<>();
        expected.add(activeRoute);

        when(routeRepository.findByStatusWithCities(RouteStatus.ACTIVE)).thenReturn(expected);

        List<Route> result = routeService.findAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("MSK-IST", result.get(0).getRouteNumber());

        verify(routeRepository).findByStatusWithCities(RouteStatus.ACTIVE);
    }

    @Test
    void findAllActive_ShouldReturnEmptyList_WhenNoActiveRoutes() {

        when(routeRepository.findByStatusWithCities(RouteStatus.ACTIVE)).thenReturn(new ArrayList<>());

        List<Route> result = routeService.findAllActive();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(routeRepository).findByStatusWithCities(RouteStatus.ACTIVE);
    }

    @Test
    void findById_ShouldReturnRoute_WhenExists() {
        City moscow = createCity(1L, "Moscow");
        City istanbul = createCity(2L, "Istanbul");
        Route route = createRoute(1L, "MSK-IST", moscow, istanbul);

        when(routeRepository.findById(1L)).thenReturn(Optional.of(route));

        Optional<Route> result = routeService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("MSK-IST", result.get().getRouteNumber());
        verify(routeRepository).findById(1L);
    }

    @Test
    void findById_ShouldReturnEmptyOptional_WhenNotExists() {
        when(routeRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Route> result = routeService.findById(99L);

        assertFalse(result.isPresent());
        verify(routeRepository).findById(99L);
    }
}