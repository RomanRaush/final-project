package com.academy.project.model.repository;

import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RouteRepository extends JpaRepository<Route, Long> {
    Optional<Route> findByRouteNumber(String routeNumber);
    List<Route> findByStatus(RouteStatus status);
}
