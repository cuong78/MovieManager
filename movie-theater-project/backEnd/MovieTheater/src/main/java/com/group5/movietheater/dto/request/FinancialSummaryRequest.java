package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for financial summary filtering
 * Can filter by month, quarter, or date range
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialSummaryRequest {
    private Filter filter;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Filter {
        // Type of filter: "month", "quarter", or "date_range"
        private String type;

        // For month filtering
        private Integer month;
        private Integer year;

        // For quarter filtering
        private Integer quarter;
        // year is shared with month filtering

        private LocalDate startDate;
        private LocalDate endDate;
    }
}
