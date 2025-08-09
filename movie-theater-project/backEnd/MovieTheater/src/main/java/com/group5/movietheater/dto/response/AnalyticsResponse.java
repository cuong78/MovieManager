package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {
    private String period;
    private String type;
    private String filter;
    private AnalyticsData data;
    private AnalyticsTotals totals;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalyticsData {
        private List<TimeValuePair> orderVolume;
        private List<TimeValuePair> revenue;
        private List<String> peakPeriods;
        private List<String> slowPeriods;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeValuePair {
        private String time; // "hour", "date", or "month" depending on filter
        private Object value; // Can be Integer for orderVolume or BigDecimal for revenue
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalyticsTotals {
        private int orderVolume;
        private BigDecimal revenue;
    }
}
