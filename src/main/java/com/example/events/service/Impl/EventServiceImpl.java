package com.example.events.service.Impl;

import com.example.events.dto.DashboardStatsDTO;
import com.example.events.dto.EventRequestDTO;
import com.example.events.dto.RevenueAnalyticsDTO;
import com.example.events.entity.Event;
import com.example.events.entity.EventStatus;
import com.example.events.exception.BusinessException;
import com.example.events.exception.ResourceNotFoundException;
import com.example.events.repository.EventRepository;
import com.example.events.service.EventService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class EventServiceImpl implements EventService {

    private final EventRepository repository;

    @Override
    public Event createEvent(EventRequestDTO dto) {

        Event event = Event.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .location(dto.getLocation())
                .eventDate(dto.getEventDate())
                .eventTime(dto.getEventTime())
                .organizerName(dto.getOrganizerName())
                .ticketPrice(dto.getTicketPrice())
                .totalSeats(dto.getTotalSeats())
                .availableSeats(dto.getTotalSeats())
                .status(dto.getStatus() != null
                        ? dto.getStatus()
                        : EventStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        return repository.save(event);
    }

    @Override
    public Page<Event> getEvents(String search,
                                 String category,
                                 String status,
                                 Pageable pageable) {

        Specification<Event> spec = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("title")),
                                "%" + search.toLowerCase() + "%"
                        )
                );
            }

            if (category != null && !category.isBlank()) {
                predicates.add(
                        cb.equal(root.get("category"), category)
                );
            }

            if (status != null && !status.isBlank()) {
                predicates.add(
                        cb.equal(root.get("status"),
                                EventStatus.valueOf(status))
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return repository.findAll(spec, pageable);
    }

    @Override
    public Event getEventById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Event not found with id: " + id
                        ));
    }


    @Override
    public Event updateEvent(Long id, EventRequestDTO dto) {

        Event event = getEventById(id);

        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setCategory(dto.getCategory());
        event.setLocation(dto.getLocation());
        event.setEventDate(dto.getEventDate());
        event.setEventTime(dto.getEventTime());
        event.setOrganizerName(dto.getOrganizerName());
        event.setTicketPrice(dto.getTicketPrice());

        // Safe total seat update logic
        if (!event.getTotalSeats().equals(dto.getTotalSeats())) {

            int soldSeats = event.getSoldSeats();
            int newTotalSeats = dto.getTotalSeats();

            if (newTotalSeats < soldSeats) {
                throw new BusinessException(
                        "Cannot reduce total seats below sold seats"
                );
            }

            event.setTotalSeats(newTotalSeats);
            event.setAvailableSeats(newTotalSeats - soldSeats);
        }

        event.setStatus(dto.getStatus());

        return repository.save(event);
    }


    @Override
    public void deleteEvent(Long id) {
        repository.delete(getEventById(id));
    }


    @Override
    public Event bookSeats(Long id, int seats) {

        if (seats <= 0) {
            throw new BusinessException(
                    "Seats must be greater than 0"
            );
        }

        Event event = getEventById(id);

        if (event.getStatus() != EventStatus.ACTIVE) {
            throw new BusinessException(
                    "Booking allowed only for ACTIVE events"
            );
        }

        if (event.getAvailableSeats() < seats) {
            throw new BusinessException(
                    "Not enough seats available"
            );
        }

        event.setAvailableSeats(
                event.getAvailableSeats() - seats
        );

        return repository.save(event);
    }


    @Override
    public DashboardStatsDTO getDashboardStats() {

        List<Event> events = repository.findAll();

        long total = events.size();

        long active = events.stream()
                .filter(e -> e.getStatus() == EventStatus.ACTIVE)
                .count();

        BigDecimal revenue = events.stream()
                .map(Event::getRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardStatsDTO(total, active, revenue);
    }


    @Override
    public List<RevenueAnalyticsDTO> getRevenueByCategory() {

        List<Event> events = repository.findAll();

        Map<String, BigDecimal> map = new HashMap<>();

        for (Event e : events) {
            map.merge(
                    e.getCategory(),
                    e.getRevenue(),
                    BigDecimal::add
            );
        }

        return map.entrySet()
                .stream()
                .map(entry ->
                        new RevenueAnalyticsDTO(
                                entry.getKey(),
                                entry.getValue()
                        )
                )
                .toList();
    }
}
