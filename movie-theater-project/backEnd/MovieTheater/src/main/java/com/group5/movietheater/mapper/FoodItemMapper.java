package com.group5.movietheater.mapper;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.FoodItemResponse;
import com.group5.movietheater.dto.response.FoodItemAdminResponse;
import com.group5.movietheater.entity.FoodItem;

@Component
public class FoodItemMapper {

    public FoodItemResponse toFoodItemResponse(FoodItem foodItem) {
        return mapToResponse(foodItem);
    }

    public FoodItemResponse toFoodItemWithoutIdResponse(FoodItem foodItem) {
        return mapToResponse(foodItem);
    }

    public FoodItemAdminResponse toFoodItemAdminResponse(FoodItem foodItem) {
        return FoodItemAdminResponse.builder()
                .foodItemId(foodItem.getFoodItemId())
                .name(foodItem.getName())
                .price(Optional.ofNullable(foodItem.getPrice()).orElse(BigDecimal.ZERO))
                .quantityAvailable(foodItem.getQuantityAvailable())
                .purchasePrice(Optional.ofNullable(foodItem.getPurchasePrice()).orElse(BigDecimal.ZERO))
                .purchaseDate(foodItem.getPurchaseDate())
                .imageUrl(foodItem.getImageUrl())
                .status(foodItem.getStatus())
                .build();
    }

    private FoodItemResponse mapToResponse(FoodItem item) {
        return FoodItemResponse.builder()
                .foodItemId(item.getFoodItemId())
                .name(item.getName())
                .price(Optional.ofNullable(item.getPrice()).orElse(BigDecimal.ZERO))
                .quantityAvailable(item.getQuantityAvailable())
                .purchasePrice(Optional.ofNullable(item.getPurchasePrice()).orElse(BigDecimal.ZERO))
                .purchaseDate(item.getPurchaseDate())
                .imageUrl(item.getImageUrl())
                .build();
    }
}
