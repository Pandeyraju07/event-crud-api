package com.example.events.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class DashboardStatsDTO {

    private long totalEvents;
    private long activeEvents;
    private BigDecimal totalRevenue;
}
