package com.group5.movietheater.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoyaltyInfo {
    private Long userId;
    private String email;
    private String fullName;
    private int loyaltyPoints;
    private int currentPoints;
    private Integer pointsToNextTier;
    private String currentTierName;
    private Double currentTierDiscount;
}
