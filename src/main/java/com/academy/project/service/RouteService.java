package com.academy.project.service;

import com.academy.project.model.entity.Route;

import java.util.List;

public interface RouteService {
    List<Route> findAllActive();
}
