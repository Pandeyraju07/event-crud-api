package com.example.events.service;

import com.example.events.dto.DashboardStatsDTO;
import com.example.events.dto.EventRequestDTO;
import com.example.events.dto.RevenueAnalyticsDTO;
import com.example.events.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EventService {

    Event createEvent(EventRequestDTO dto);

    Page<Event> getEvents(String search,
                          String category,
                          String status,
                          Pageable pageable);

    Event getEventById(Long id);

    Event updateEvent(Long id, EventRequestDTO dto);

    void deleteEvent(Long id);

    Event bookSeats(Long id, int seats);

    DashboardStatsDTO getDashboardStats();

    List<RevenueAnalyticsDTO> getRevenueByCategory();
}
