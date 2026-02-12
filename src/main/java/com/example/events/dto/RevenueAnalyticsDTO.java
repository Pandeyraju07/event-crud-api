package com.example.events.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class RevenueAnalyticsDTO {

    private String category;
    private BigDecimal revenue;
}
