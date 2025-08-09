package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FoodComboDetailAdminResponse {
    private Long foodComboId;
    private String name;
    private BigDecimal price;
    private boolean limitedQuantity;
    private Integer quantityAvailable;
    private String imageUrl;
    private String description;
    private Boolean status; // Admin có thể thấy status để quản lý
    private List<FoodComboItemDTO> items;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FoodComboItemDTO {
        private Long foodItemId;
        private String name;
        private int quantity;
    }
}
