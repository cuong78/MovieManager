package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for custom date range financial summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomDateRangeFinancialSummaryRequest {
    private LocalDate startDate;
    private LocalDate endDate;
}
