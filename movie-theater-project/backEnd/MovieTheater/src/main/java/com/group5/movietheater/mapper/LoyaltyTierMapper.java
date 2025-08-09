package com.group5.movietheater.mapper;

import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.LoyaltyTierResponse;
import com.group5.movietheater.entity.LoyaltyTier;

@Component
public class LoyaltyTierMapper {
    public LoyaltyTierResponse mapToDto(LoyaltyTier tier) {
        return LoyaltyTierResponse.builder()
                .id(tier.getId())
                .tierName(tier.getTierName())
                .thresholdPoints(tier.getThresholdPoints())
                .discountPercentage(tier.getDiscountPercentage())
                .build();
    }
}
