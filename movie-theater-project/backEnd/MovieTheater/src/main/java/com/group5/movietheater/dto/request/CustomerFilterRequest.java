package com.group5.movietheater.dto.request;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerFilterRequest {
    private String keyword;
    private String loyaltyTier;
    private Integer minBookingCount;
    private Integer maxBookingCount;
    private BigDecimal minTotalSpending;
    private BigDecimal maxTotalSpending;
    private String sortBy;
    private String sortDirection;
    private Integer page;
    private Integer size;
}
