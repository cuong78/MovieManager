package com.group5.movietheater.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductPerformanceRequest {
    private String productName; // Optional product name filter
    private DateRange dateRange;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DateRange {
        private String startDate; // Format: "YYYY-MM-DD"
        private String endDate; // Format: "YYYY-MM-DD"
    }
}
