package com.academy.project.model.entity;

import com.academy.project.model.entity.enums.RouteStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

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
    @Column(name = "departure_city", nullable = false, length = 100)
    private String departureCity;
    @Column(name = "arrival_city", nullable = false, length = 100)
    private String arrivalCity;
    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;
    @Column(name = "arrival_time", nullable = false)
    private LocalTime arrivalTime;
    @Column(name = "flight_duration_minutes", nullable = false)
    private Integer flightDurationMinutes;
    @Column(name = "days_of_week", nullable = false, length = 20)
    private String daysOfWeek;
    @Column(name = "total_seats", nullable = false)
    private int totalSeats;
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;
    @Column(name = "valid_until")
    private LocalDate validUntil;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RouteStatus status = RouteStatus.ACTIVE;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
