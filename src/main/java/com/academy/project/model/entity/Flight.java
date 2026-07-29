package com.academy.project.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "flights")
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "flight_number", nullable = false, length = 20)
    private String flightNumber;
    @Column(name = "departure_city", nullable = false, length = 100)
    private String departureCity;
    @Column(name = "arrival_city", nullable = false, length = 100)
    private String arrivalCity;
    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;
    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;
    @Column(name = "total_seats", nullable = false)
    private int totalSeats;
    @Column(name = "occupied_seats", nullable = false)
    private int occupiedSeats = 0;
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;
    @Column(name = "current_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentPrice;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightStatus status = FlightStatus.SCHEDULED;
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}