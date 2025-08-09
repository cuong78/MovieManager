package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for custom date range financial summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomDateRangeFinancialSummaryResponse {
    private String period;
    private BigDecimal totalRevenue;
    private BigDecimal totalExpense;
    private BigDecimal netProfit;
    private String status; // "profit" or "loss"
    private List<DailyBreakdownItem> dailyBreakdown;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyBreakdownItem {
        private String date;
        private BigDecimal revenue;
        private BigDecimal expense;
        private BigDecimal netProfit;
    }
}
