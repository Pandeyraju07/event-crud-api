package com.example.events.repository;

import com.example.events.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>,
        JpaSpecificationExecutor<Event> {

    @Query("SELECT SUM(e.ticketPrice * (e.totalSeats - e.availableSeats)) FROM Event e")
    BigDecimal calculateTotalRevenue();
}
