package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.FoodItemRequest;
import com.group5.movietheater.dto.request.FoodItemUpdateRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.FoodItemService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@EnableMethodSecurity
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@SecurityRequirement(name = "api")
public class FoodItemController {
    
    private static final String ADMIN_ROLE = "hasRole('ADMIN')";
    
    private final FoodItemService foodItemService;

    // Member APIs - chỉ trả về active food items, không có status
    @GetMapping("/foodItems/getAll")
    public ResponseEntity<ResponseObject> getAllFoodItems() {
        return ResponseEntity.ok(foodItemService.getAllFoodItems());
    }

    @GetMapping("/foodItems/{id}")
    public ResponseEntity<ResponseObject> getFoodItemById(@PathVariable Long id) {
        ResponseObject response = foodItemService.getFoodItemById(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // Admin APIs - trả về tất cả food items (active + soft deleted), có status
    @PreAuthorize(ADMIN_ROLE)
    @GetMapping("/admin/foodItems/getAll")
    public ResponseEntity<ResponseObject> getAllFoodItemsForAdmin() {
        return ResponseEntity.ok(foodItemService.getAllFoodItemsForAdmin());
    }

    @PreAuthorize(ADMIN_ROLE)
    @GetMapping("/admin/foodItems/{id}")
    public ResponseEntity<ResponseObject> getFoodItemByIdForAdmin(@PathVariable Long id) {
        ResponseObject response = foodItemService.getFoodItemByIdForAdmin(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // Common APIs - Chỉ admin mới có quyền tạo, sửa, xóa
    @PreAuthorize(ADMIN_ROLE)
    @PutMapping("/foodItems/{id}")
    public ResponseEntity<ResponseObject> updateFoodItem(
            @PathVariable Long id, @Valid @RequestBody FoodItemUpdateRequest foodItem) {
        ResponseObject updatedFoodItem = foodItemService.updateFoodItem(id, foodItem);
        return ResponseEntity.ok(updatedFoodItem);
    }

    @PreAuthorize(ADMIN_ROLE)
    @PostMapping("/foodItems")
    public ResponseEntity<ResponseObject> create(@Valid @RequestBody FoodItemRequest request) {
        ResponseObject response = foodItemService.createFoodItem(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PreAuthorize(ADMIN_ROLE)
    @DeleteMapping("/foodItems/{id}")
    public ResponseEntity<ResponseObject> delete(@PathVariable Long id) {
        ResponseObject response = foodItemService.deleteFoodItem(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PreAuthorize(ADMIN_ROLE)
    @PatchMapping("/foodItems/{id}/activate")
    public ResponseEntity<ResponseObject> activateFoodItem(@PathVariable Long id) {
        ResponseObject response = foodItemService.activateFoodItem(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
