package com.group5.movietheater.dto.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodComboRequest {
    @NotBlank(message = "Combo name must not be blank")
    private String name;

    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be >= 0")
    private BigDecimal price;

    private boolean limitedQuantity;

    private Integer quantityAvailable;

    private String description;

    private String imageUrl;

    @NotEmpty(message = "Combo must have at least one food item")
    private List<@Valid FoodComboItemRequest> items;
}
