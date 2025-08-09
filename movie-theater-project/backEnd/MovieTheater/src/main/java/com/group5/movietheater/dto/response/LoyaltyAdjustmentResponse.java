package com.group5.movietheater.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoyaltyAdjustmentResponse {
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private int previousPoints;
    private int newPoints;
    private String adjustmentType;
    private int adjustedAmount;
    private String reason;
    private String adjustedBy;
    private String adjustmentDate;
}
