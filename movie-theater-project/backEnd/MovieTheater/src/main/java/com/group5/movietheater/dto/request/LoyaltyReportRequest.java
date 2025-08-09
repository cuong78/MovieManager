package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.Data;

@Data
public class LoyaltyReportRequest {
    private LocalDate startDate;
    private LocalDate endDate;
}
