package com.group5.movietheater.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsRequest {
    private String type; // "movie", "food", or "all"
    private String filter; // "hour", "day", or "month"
    private DateRange dateRange;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DateRange {
        private String startDate; // Format: "YYYY-MM-DD" or "YYYY-MM" depending on filter
        private String endDate;
    }
}
