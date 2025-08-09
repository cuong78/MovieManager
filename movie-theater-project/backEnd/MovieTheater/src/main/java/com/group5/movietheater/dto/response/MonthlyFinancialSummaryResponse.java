package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for monthly financial summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyFinancialSummaryResponse {
    private String period;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpense;
    private BigDecimal netProfit;
    private String status; // "profit" or "loss"
    private List<WeeklyBreakdownItem> weeklyBreakdown;
    private ComparisonData comparison;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyBreakdownItem {
        private Integer week;
        private BigDecimal revenue;
        private BigDecimal expense;
        private BigDecimal netProfit;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComparisonData {
        private PreviousPeriod previousMonth;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PreviousPeriod {
        private Integer month;
        private Integer year;
        private BigDecimal netProfit;
        private String profitChange; // e.g., "+20%", "-15%"
    }
}
