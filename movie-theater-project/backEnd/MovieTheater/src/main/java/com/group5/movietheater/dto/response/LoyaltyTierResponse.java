package com.group5.movietheater.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoyaltyTierResponse {
    private Long id;
    private String tierName;
    private Integer thresholdPoints;
    private Double discountPercentage;
}
