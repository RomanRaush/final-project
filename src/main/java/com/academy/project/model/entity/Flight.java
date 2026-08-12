package com.academy.project.model.entity;

import com.academy.project.model.entity.enums.FlightStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "flights")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    @ToString.Exclude
    private Route route;
    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;
    @Column(name = "arrival_time", nullable = false)
    private LocalTime arrivalTime;
    @Column(name = "occupied_seats", nullable = false)
    private int occupiedSeats = 0;
    @Column(name = "current_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentPrice;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightStatus status = FlightStatus.SCHEDULED;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public String getDepartureCity() {
        return route.getDepartureCity();
    }

    public String getArrivalCity() {
        return route.getArrivalCity();
    }

    public int getTotalSeats() {
        return route.getTotalSeats();
    }

    public String getFlightNumber() {
        return route.getRouteNumber() + "-" + id;
    }

    @Override
    public String toString() {
        return "Flight{" +
                "id=" + id +
                ", routeNumber=" + (route != null ? route.getRouteNumber() : "null") +
                ", departureTime=" + departureTime +
                ", currentPrice=" + currentPrice +
                ", status=" + status +
                '}';
    }
}