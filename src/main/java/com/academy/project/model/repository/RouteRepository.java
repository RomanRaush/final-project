package com.academy.project.model.repository;

import com.academy.project.model.entity.Route;
import com.academy.project.model.entity.enums.RouteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RouteRepository extends JpaRepository<Route, Long> {
    Optional<Route> findByRouteNumber(String routeNumber);
    @Query("SELECT r FROM Route r JOIN FETCH r.departureCity JOIN FETCH r.arrivalCity WHERE r.status = :status")
    List<Route> findByStatusWithCities(@Param("status") RouteStatus status);
}
