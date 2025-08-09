package com.group5.movietheater.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for quarterly financial summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuarterlyFinancialSummaryRequest {
    private Integer quarter;
    private Integer year;
}
