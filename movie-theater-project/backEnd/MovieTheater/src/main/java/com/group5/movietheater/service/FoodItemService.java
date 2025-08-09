package com.group5.movietheater.service;

import com.group5.movietheater.dto.request.FoodItemRequest;
import com.group5.movietheater.dto.request.FoodItemUpdateRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface FoodItemService {
    // Member APIs - chỉ trả về active items, không có status
    ResponseObject getAllFoodItems();
    ResponseObject getFoodItemById(Long id);

    // Admin APIs - trả về tất cả items (active + soft deleted), có status
    ResponseObject getAllFoodItemsForAdmin();
    ResponseObject getFoodItemByIdForAdmin(Long id);

    // Common APIs
    ResponseObject updateFoodItem(Long id, FoodItemUpdateRequest request);
    ResponseObject createFoodItem(FoodItemRequest request);
    ResponseObject deleteFoodItem(Long id);
    ResponseObject activateFoodItem(Long id); // Restore soft deleted item
}
