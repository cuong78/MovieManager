package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for expense report
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseReportResponse {
    private String period;
    private BigDecimal startingBalance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal endingBalance; // startingBalance + totalIncome - totalExpenses
    private BigDecimal salaryExpenses;
    private List<ExpenseItem> expenses;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExpenseItem {
        private String category;
        private String date;
        private String description;
        private BigDecimal amount;
        private BigDecimal runningBalance; // Optional: can be calculated in the frontend
    }
}
