package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductPerformanceResponse {
    private String period;
    private List<ProductPerformance> products;
    private List<ProductPerformance> topPerformers;
    private List<ProductPerformance> bottomPerformers;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductPerformance {
        private String productName;
        private String productType;
        private int unitsSold;
        private BigDecimal revenue;
        private BigDecimal returnRate; // (Canceled orders ÷ Total orders) × 100%
        private BigDecimal score;
    }
}
