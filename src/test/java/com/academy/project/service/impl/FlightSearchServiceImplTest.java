package com.academy.project.service.impl;

import com.academy.project.dto.FlightSearchForm;
import com.academy.project.dto.FlightSearchProjection;
import com.academy.project.model.repository.FlightRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightSearchServiceImplTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private FlightSearchServiceImpl flightSearchService;

    @Test
    void search_ShouldReturnPageOfProjections() {
        // Подготовка формы
        FlightSearchForm form = new FlightSearchForm();
        form.setDepartureCityId(1L);
        form.setArrivalCityId(2L);
        form.setDate(LocalDate.of(2026, 8, 20));

        Pageable pageable = PageRequest.of(0, 10);

        // Создаём мок-проекцию
        FlightSearchProjection projection = mock(FlightSearchProjection.class);
        Page<FlightSearchProjection> expectedPage = new PageImpl<>(List.of(projection), pageable, 1);

        // Мокаем вызов репозитория
        when(flightRepository.searchFlights(
                eq(1L), eq(2L), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable)
        )).thenReturn(expectedPage);

        // Вызываем метод
        Page<FlightSearchProjection> result = flightSearchService.search(form, pageable);

        // Проверяем результат
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());

        // Проверяем, что репозиторий вызван с правильными параметрами
        verify(flightRepository).searchFlights(
                eq(1L), eq(2L), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable)
        );
    }
}