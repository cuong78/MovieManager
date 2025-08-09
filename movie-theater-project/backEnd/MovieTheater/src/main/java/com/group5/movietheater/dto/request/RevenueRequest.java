package com.group5.movietheater.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RevenueRequest {
    @Min(value = 1, message = "Month must be between 1-12")
    @Max(value = 12, message = "Month must be between 1-12")
    private Integer month;

    @Min(value = 2000, message = "Year must be after 2000")
    private Integer year;
}
