package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodItemAdminResponse {
    private Long foodItemId;
    private String name;
    private BigDecimal price;
    private Integer quantityAvailable;
    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private String imageUrl;
    private Boolean status; // Admin có thể thấy status để quản lý
}
