package com.group5.movietheater.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodItemQuantityUpdateRequest {

    @NotNull(message = "Quantity to add cannot be null")
    @Min(value = 1, message = "Quantity to add must be at least 1")
    private Integer quantityToAdd;

    @NotNull(message = "Purchase price cannot be null")
    @Min(value = 0, message = "Purchase price cannot be negative")
    private BigDecimal purchasePrice;
}
