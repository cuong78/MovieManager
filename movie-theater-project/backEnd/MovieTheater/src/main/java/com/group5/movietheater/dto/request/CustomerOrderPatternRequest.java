package com.group5.movietheater.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerOrderPatternRequest {
    private Filter filter;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Filter {
        private String category; // "movie" or "food"
        private DateRange dateRange;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DateRange {
        private String startDate; // Format: "YYYY-MM-DD"
        private String endDate; // Format: "YYYY-MM-DD"
    }
}
