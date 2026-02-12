package com.example.events.controller;

import com.example.events.dto.DashboardStatsDTO;
import com.example.events.dto.EventRequestDTO;
import com.example.events.dto.RevenueAnalyticsDTO;
import com.example.events.entity.Event;
import com.example.events.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService service;

    @PostMapping
    public ResponseEntity<Event> createEvent(
            @Valid @RequestBody EventRequestDTO dto) {
        return ResponseEntity.ok(service.createEvent(dto));
    }

    @GetMapping
    public ResponseEntity<Page<Event>> getEvents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getEvents(search, category, status, pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getEventById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequestDTO dto) {
        return ResponseEntity.ok(service.updateEvent(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        service.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/book")
    public ResponseEntity<Event> bookSeats(
            @PathVariable Long id,
            @RequestParam int seats) {

        return ResponseEntity.ok(
                service.bookSeats(id, seats)
        );
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<DashboardStatsDTO> stats() {
        return ResponseEntity.ok(service.getDashboardStats());
    }

    @GetMapping("/dashboard/revenue")
    public ResponseEntity<List<RevenueAnalyticsDTO>> revenue() {
        return ResponseEntity.ok(service.getRevenueByCategory());
    }
}
