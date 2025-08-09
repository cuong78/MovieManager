package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for expense report filtering
 * Can filter by month or date range
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseReportRequest {
    // Format: "yyyy-MM" (e.g., "2023-11")
    private String month;

    private LocalDate startDate;
    private LocalDate endDate;
}
