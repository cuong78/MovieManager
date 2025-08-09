package com.group5.movietheater.mapper;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.LoyaltyResponse;
import com.group5.movietheater.dto.response.UserLoyaltyInfo;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.Loyalty;
import com.group5.movietheater.entity.LoyaltyTier;
import com.group5.movietheater.entity.User;

@Component
public class LoyaltyMapper {

    public UserLoyaltyInfo mapToUserLoyaltyInfo(User user, LoyaltyTier tier) {
        if (user == null || user.getCustomerLoyalty() == null) {
            return null;
        }

        CustomerLoyalty customerLoyalty = user.getCustomerLoyalty();
        int currentPoints = customerLoyalty.getCurrentPoints();
        Integer pointsToNextTier = null;

        String tierName = null;
        Double discount = null;

        // Luôn tính tier kế tiếp dù tier hiện tại là null
        Loyalty loyaltyProgram = tier != null ? tier.getLoyaltyProgram() : null;

        if (tier != null && currentPoints >= tier.getThresholdPoints()) {
            tierName = tier.getTierName();
            discount = tier.getDiscountPercentage();
        }

        if (loyaltyProgram != null) {
            List<LoyaltyTier> sortedTiers = loyaltyProgram.getTiers().stream()
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparingInt(LoyaltyTier::getThresholdPoints))
                    .toList();

            for (LoyaltyTier t : sortedTiers) {
                if (currentPoints < t.getThresholdPoints()) {
                    pointsToNextTier = t.getThresholdPoints() - currentPoints;
                    break;
                }
            }
        }

        return UserLoyaltyInfo.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .loyaltyPoints(customerLoyalty.getLoyaltyPoints())
                .currentPoints(currentPoints)
                .currentTierName(tierName)
                .currentTierDiscount(discount)
                .pointsToNextTier(pointsToNextTier)
                .build();
    }

    public LoyaltyResponse mapToLoyaltyResponse(Loyalty loyalty) {
        if (loyalty == null) return null;
        LoyaltyResponse dto = new LoyaltyResponse();
        dto.setId(loyalty.getId());
        dto.setProgramName(loyalty.getProgramName());
        dto.setDescription(loyalty.getDescription());
        dto.setStatus(loyalty.getStatus());
        dto.setStartDate(loyalty.getStartDate());
        dto.setEndDate(loyalty.getEndDate());
        return dto;
    }
}
