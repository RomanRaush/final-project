package com.academy.project.model.entity;

import com.academy.project.model.entity.enums.RouteStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a route (flight template). It holds departure and arrival cities,
 * total seats, base price, but no time/days (those are specified when creating flights).
 */
@Entity
@Table(name = "routes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "route_number", nullable = false, unique = true, length = 20)
    private String routeNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departure_city_id", nullable = false)
    private City departureCity;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arrival_city_id", nullable = false)
    private City arrivalCity;
    @Column(name = "total_seats", nullable = false)
    private int totalSeats;
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RouteStatus status = RouteStatus.ACTIVE;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    /** Helper methods to avoid lazy loading issues in templates. */
    public String getDepartureCityName() {
        return departureCity != null ? departureCity.getName() : "";
    }

    public String getArrivalCityName() {
        return arrivalCity != null ? arrivalCity.getName() : "";
    }
}