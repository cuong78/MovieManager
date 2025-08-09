package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PromotionResponse {
    private Long promotionId;
    private String title;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal discountValue;
    private BigDecimal minimumOrderValue;
    private String requiredLoyaltyTierName;
    private String description;
    private String imageUrl;
    private boolean status;
}
