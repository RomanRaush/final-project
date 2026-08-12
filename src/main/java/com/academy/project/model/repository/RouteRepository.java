package com.academy.project.model.repository;

import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Long> {
    List<Route> findByStatus(RouteStatus status);
}
