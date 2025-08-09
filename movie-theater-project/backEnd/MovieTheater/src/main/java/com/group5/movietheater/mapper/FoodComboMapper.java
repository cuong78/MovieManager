package com.group5.movietheater.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.FoodComboDetailResponse;
import com.group5.movietheater.dto.response.FoodComboResponse;
import com.group5.movietheater.dto.response.FoodComboAdminResponse;
import com.group5.movietheater.dto.response.FoodComboDetailAdminResponse;
import com.group5.movietheater.entity.FoodCombo;

@Component
public class FoodComboMapper {

    public static FoodComboResponse toFoodComboResponse(FoodCombo combo) {
        return FoodComboResponse.builder()
                .comboId(combo.getFoodComboId())
                .name(combo.getName())
                .price(combo.getPrice())
                .limitedQuantity(combo.isLimitedQuantity())
                .quantityAvailable(combo.getQuantityAvailable())
                .description(combo.getDescription())
                .imageUrl(combo.getImageUrl())
                .build();
    }

    public static FoodComboAdminResponse toFoodComboAdminResponse(FoodCombo combo) {
        return FoodComboAdminResponse.builder()
                .comboId(combo.getFoodComboId())
                .name(combo.getName())
                .price(combo.getPrice())
                .limitedQuantity(combo.isLimitedQuantity())
                .quantityAvailable(combo.getQuantityAvailable())
                .description(combo.getDescription())
                .imageUrl(combo.getImageUrl())
                .status(combo.getStatus())
                .build();
    }

    public static FoodComboDetailResponse toFoodComboDetailResponse(FoodCombo combo) {
        List<FoodComboDetailResponse.FoodComboItemDTO> items = combo.getItems().stream()
                .map(item -> new FoodComboDetailResponse.FoodComboItemDTO(
                        item.getFoodItem().getFoodItemId(), item.getFoodItem().getName(), item.getQuantity()))
                .toList();

        return new FoodComboDetailResponse(
                combo.getFoodComboId(),
                combo.getName(),
                combo.getPrice(),
                combo.isLimitedQuantity(),
                combo.getQuantityAvailable(),
                combo.getImageUrl(),
                combo.getDescription(),
                items);
    }

    public static FoodComboDetailAdminResponse toFoodComboDetailAdminResponse(FoodCombo combo) {
        List<FoodComboDetailAdminResponse.FoodComboItemDTO> items = combo.getItems().stream()
                .map(item -> new FoodComboDetailAdminResponse.FoodComboItemDTO(
                        item.getFoodItem().getFoodItemId(), item.getFoodItem().getName(), item.getQuantity()))
                .toList();

        return new FoodComboDetailAdminResponse(
                combo.getFoodComboId(),
                combo.getName(),
                combo.getPrice(),
                combo.isLimitedQuantity(),
                combo.getQuantityAvailable(),
                combo.getImageUrl(),
                combo.getDescription(),
                combo.getStatus(),
                items);
    }
}
