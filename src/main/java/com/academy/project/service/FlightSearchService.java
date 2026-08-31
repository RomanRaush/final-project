package com.academy.project.service;

import com.academy.project.dto.FlightSearchForm;
import com.academy.project.model.projection.FlightSearchProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FlightSearchService {
    Page<FlightSearchProjection> search(FlightSearchForm form, Pageable pageable);
}