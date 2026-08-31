package com.academy.project.service.impl;

import com.academy.project.dto.FlightSearchForm;
import com.academy.project.model.projection.FlightSearchProjection;
import com.academy.project.model.repository.FlightRepository;
import com.academy.project.service.FlightSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlightSearchServiceImpl implements FlightSearchService {

    private final FlightRepository flightRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<FlightSearchProjection> search(FlightSearchForm form, Pageable pageable) {

        log.info("Searching flights: fromCityId={}, toCityId={}, date={}",
                form.getDepartureCityId(), form.getArrivalCityId(), form.getDate());

        LocalDateTime start = form.getDate().atStartOfDay();
        LocalDateTime end = form.getDate().atTime(LocalTime.MAX);

        Page<FlightSearchProjection> result = flightRepository.searchFlights(
                form.getDepartureCityId(),
                form.getArrivalCityId(),
                start,
                end,
                pageable
        );
        log.info("Found {} flights", result.getTotalElements());
        return result;
    }
}