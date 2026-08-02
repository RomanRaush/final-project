package com.academy.project.model.entity;

import com.academy.project.model.entity.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Exclude
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    @ToString.Exclude
    private Flight flight;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "luggage_option_id")
    @ToString.Exclude
    private LuggageOption luggageOption;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "priority_option_id")
    @ToString.Exclude
    private PriorityOption priorityOption;
    @Column(name = "final_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal finalPrice;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.BOOKED;
    @Column(name = "booking_time", updatable = false)
    private LocalDateTime bookingTime;
    @Column(name = "payment_time")
    private LocalDateTime paymentTime;

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", finalPrice=" + finalPrice +
                ", status=" + status +
                ", bookingTime=" + bookingTime +
                '}';
    }
}