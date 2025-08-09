package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerOrderPatternResponse {
    private String customerId;
    private String name;
    private int totalOrders;
    private BigDecimal avgOrderValue;
    private LocalDateTime lastOrderDate;
}
