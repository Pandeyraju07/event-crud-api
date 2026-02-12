package com.example.events.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId;

    private String title;
    private String description;
    private String category;
    private String location;

    private LocalDate eventDate;
    private LocalTime eventTime;

    private String organizerName;

    private BigDecimal ticketPrice;

    private Integer totalSeats;
    private Integer availableSeats;

    @Enumerated(EnumType.STRING)
    private EventStatus status;


    private LocalDateTime createdAt;

    public int getSoldSeats() {
        return totalSeats - availableSeats;
    }

    public BigDecimal getRevenue() {
        return ticketPrice.multiply(
                BigDecimal.valueOf(getSoldSeats())
        );
    }
}
