package com.academy.project.model.entity;

import com.academy.project.model.entity.enums.FlightStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
    @Column(name = "flight_number", nullable = false, unique = true, length = 50)
    private String flightNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    @ToString.Exclude
    private Route route;
    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;
    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;
    @Column(name = "occupied_seats", nullable = false)
    private int occupiedSeats = 0;
    @Column(name = "current_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentPrice;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightStatus status = FlightStatus.SCHEDULED;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public City getDepartureCity() {
        return route.getDepartureCity();
    }

    public City getArrivalCity() {
        return route.getArrivalCity();
    }

    public int getTotalSeats() {
        return route.getTotalSeats();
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