package com.group5.movietheater.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodComboAdminResponse {
    private Long comboId;
    private String name;
    private BigDecimal price;
    private boolean limitedQuantity;
    private Integer quantityAvailable;
    private String description;
    private String imageUrl;
    private Boolean status; // Admin có thể thấy status để quản lý
}
