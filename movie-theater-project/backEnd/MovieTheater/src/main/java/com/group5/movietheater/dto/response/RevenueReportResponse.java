package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class RevenueReportResponse {
    private Map<String, BigDecimal> summary;
    private List<Map<String, Object>> details;
}
