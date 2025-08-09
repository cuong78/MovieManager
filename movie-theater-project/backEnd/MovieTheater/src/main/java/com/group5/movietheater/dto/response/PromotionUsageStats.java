package com.group5.movietheater.dto.response;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PromotionUsageStats {
    private Long promotionId;
    private String promotionName;
    private int timesUsed;
    private BigDecimal totalDiscounted;
    private BigDecimal totalRevenue;
}
