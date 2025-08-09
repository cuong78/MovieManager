package com.group5.movietheater.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.group5.movietheater.enums.LoyaltyAdjustmentType;

import lombok.Data;

@Data
public class LoyaltyPointsAdjustmentRequest {
    @NotNull(message = "Adjustment type is required")
    private LoyaltyAdjustmentType adjustmentType;

    @Min(value = 1, message = "Point amount must be positive")
    private int pointAmount;

    @NotBlank(message = "Reason is required")
    private String reason;

    // Removed customerIdentifier since we'll get it from path
}
