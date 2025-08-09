package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for financial summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialSummaryResponse {
    private String period;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpense;
    private BigDecimal netProfit;
    private String status; // "profit" or "loss"
    private List<BreakdownItem> breakdown; // Weekly or monthly breakdown
    private ComparisonData comparison; // Comparison with previous period

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BreakdownItem {
        // For month filter: week number
        private Integer week;
        // For quarter filter: month name
        private String month;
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
        private PreviousPeriod previousQuarter;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PreviousPeriod {
        private Integer month;
        private Integer quarter;
        private Integer year;
        private BigDecimal netProfit;
        private String profitChange; // e.g., "+20%", "-15%"
    }
}
