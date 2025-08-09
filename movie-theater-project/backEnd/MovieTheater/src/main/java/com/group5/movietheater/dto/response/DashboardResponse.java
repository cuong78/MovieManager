package com.group5.movietheater.dto.response;

import java.time.LocalDate;
import java.util.Map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardResponse {
    private int totalOrders;
    private Map<String, Integer> ordersByCategory;
    private Map<String, Integer> statusDistribution;
    private Map<LocalDate, Long> ordersPerDay;
}
