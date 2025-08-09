package com.group5.movietheater.dto.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodOnlyBookingRequest {
    private List<FoodItemOrder> foodItems;
    private List<FoodComboOrder> foodCombos;
}
