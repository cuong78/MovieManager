package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateTierRequest {
    private String tierName;
    private Integer thresholdPoints;
    private Double discountPercentage;
    private LocalDate effectiveFrom;
}
