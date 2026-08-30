package com.academy.project.service.impl;

import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import com.academy.project.model.repository.RouteRepository;
import com.academy.project.service.RouteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;

    @Override
    public List<Route> findAllActive() {
        return routeRepository.findByStatusWithCities(RouteStatus.ACTIVE);
    }

    @Override
    public List<Route> findAll() {
        return routeRepository.findAll();
    }

    @Override
    public Optional<Route> findById(Long id) {
        return routeRepository.findById(id);
    }

    @Override
    @Transactional
    public Route save(Route route) {
        boolean isNew = route.getId() == null;
        Route saved = routeRepository.save(route);
        if (isNew) {
            log.info("Created new route: id={}, routeNumber={}", saved.getId(), saved.getRouteNumber());
        } else {
            log.info("Updated route: id={}, routeNumber={}", saved.getId(), saved.getRouteNumber());
        }
        return saved;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        log.warn("Deleting route with id={}", id);
        routeRepository.deleteById(id);
    }
}
