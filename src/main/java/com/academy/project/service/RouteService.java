package com.academy.project.service;

import com.academy.project.model.entity.Route;

import java.util.List;
import java.util.Optional;

public interface RouteService {
    List<Route> findAllActive();
    List<Route> findAll();
    Optional<Route> findById(Long id);
    Route save(Route route);
    void deleteById(Long id);
}
