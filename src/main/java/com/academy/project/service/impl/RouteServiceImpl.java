package com.academy.project.service.impl;

import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import com.academy.project.model.repository.RouteRepository;
import com.academy.project.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;

    @Override
    public List<Route> findAllActive() {
        return routeRepository.findByStatus(RouteStatus.ACTIVE);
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
        return routeRepository.save(route);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        routeRepository.deleteById(id);
    }
}
