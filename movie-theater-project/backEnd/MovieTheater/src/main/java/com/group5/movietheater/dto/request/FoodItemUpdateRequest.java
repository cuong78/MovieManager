package com.group5.movietheater.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class FoodItemUpdateRequest {

    @NotBlank(message = "Name must not be blank")
    private String name;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    private String imageUrl;

    @Min(value = 0, message = "Quantity to add must be >= 0")
    private Integer quantityToAdd;

    @DecimalMin(value = "0.0", inclusive = false, message = "Purchase price must be greater than 0")
    private BigDecimal purchasePrice;
}
