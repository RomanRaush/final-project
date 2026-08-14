package com.academy.project.service.impl;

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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RouteServiceImplTest {

    @Mock
    private RouteRepository routeRepository;
    @InjectMocks
    private RouteServiceImpl routeService;

    @Test
    void findAllActive_ShouldReturnActiveRoutes_WhenExist() {

        Route activeRoute = Route.builder()
                .routeNumber("1001")
                .departureCity("Moscow")
                .arrivalCity("Istanbul")
                .status(RouteStatus.ACTIVE)
                .build();

        List<Route> expected = new ArrayList<>();
        expected.add(activeRoute);

        when(routeRepository.findByStatus(RouteStatus.ACTIVE)).thenReturn(expected);

        List<Route> result = routeService.findAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1001", result.get(0).getRouteNumber());

        verify(routeRepository).findByStatus(RouteStatus.ACTIVE);
    }

    @Test
    void findAllActive_ShouldReturnEmptyList_WhenNoActiveRoutes() {

        when(routeRepository.findByStatus(RouteStatus.ACTIVE)).thenReturn(new ArrayList<>());

        List<Route> result = routeService.findAllActive();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(routeRepository).findByStatus(RouteStatus.ACTIVE);
    }
}
