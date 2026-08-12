package com.academy.project.service.impl;

import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import com.academy.project.model.repository.RouteRepository;
import com.academy.project.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;

    @Override
    public List<Route> findAllActive() {
        return routeRepository.findByStatus(RouteStatus.ACTIVE);
    }
}
