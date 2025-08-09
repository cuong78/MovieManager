package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.FoodItemRequest;
import com.group5.movietheater.dto.request.FoodItemUpdateRequest;
import com.group5.movietheater.dto.response.FoodItemResponse;
import com.group5.movietheater.dto.response.FoodItemAdminResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodItemPurchaseHistory;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.FoodItemMapper;
import com.group5.movietheater.repository.FoodComboItemRepository;
import com.group5.movietheater.repository.FoodItemPurchaseHistoryRepository;
import com.group5.movietheater.repository.FoodItemRepository;
import com.group5.movietheater.service.FoodItemService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodItemServiceImpl implements FoodItemService {

    private static final String FOOD_ITEM_NOT_FOUND = "Food item not found with id: ";
    private static final String FOOD_ITEM_IN_USE = "Cannot delete food item. It is used in one or more combos.";

    private final FoodItemRepository foodItemRepository;
    private final FoodItemMapper foodItemMapper;
    private final FoodComboItemRepository foodComboItemRepository;
    private final FoodItemPurchaseHistoryRepository foodItemPurchaseHistoryRepository;

    @Override
    public ResponseObject getAllFoodItems() {
        List<FoodItemResponse> foodItems = foodItemRepository.findAllActive().stream()
                .map(foodItemMapper::toFoodItemResponse)
                .collect(Collectors.toList());

        return new ResponseObject(HttpStatus.OK.value(), "List of food items", foodItems);
    }

    @Override
    public ResponseObject getAllFoodItemsForAdmin() {
        List<FoodItemAdminResponse> foodItems = foodItemRepository.findAll().stream()
                .map(foodItemMapper::toFoodItemAdminResponse)
                .collect(Collectors.toList());

        return new ResponseObject(HttpStatus.OK.value(), "List of all food items for admin", foodItems);
    }

    @Override
    public ResponseObject getFoodItemById(Long id) {
        return foodItemRepository
                .findActiveById(id)
                .map(item -> new ResponseObject(
                        HttpStatus.OK.value(),
                        "Food item retrieved successfully",
                        foodItemMapper.toFoodItemWithoutIdResponse(item)))
                .orElseThrow(() -> new ResourceNotFoundException(FOOD_ITEM_NOT_FOUND + id));
    }

    @Override
    public ResponseObject getFoodItemByIdForAdmin(Long id) {
        return foodItemRepository
                .findById(id)
                .map(item -> new ResponseObject(
                        HttpStatus.OK.value(),
                        "Food item retrieved successfully for admin",
                        foodItemMapper.toFoodItemAdminResponse(item)))
                .orElseThrow(() -> new ResourceNotFoundException(FOOD_ITEM_NOT_FOUND + id));
    }

@Override
public ResponseObject createFoodItem(FoodItemRequest request) {
    if (foodItemRepository.existsByNameIgnoreCaseAndActive(request.getName())) {
        return new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Food item name already exists", null);
    }

    FoodItem item = new FoodItem();
    item.setName(request.getName());
    item.setPrice(request.getPrice());
    item.setQuantityAvailable(request.getQuantityAvailable());
    item.setImageUrl(Optional.ofNullable(request.getImageUrl()).orElse(""));
    item.setPurchasePrice(request.getPurchasePrice());
    item.setPurchaseDate(LocalDate.now());
    item.setStatus(true); // Set status to active by default

    foodItemRepository.save(item);

    if (shouldSaveInitialHistory(request)) {
        savePurchaseHistory(item, request.getQuantityAvailable(), request.getPurchasePrice());
    }

    return new ResponseObject(HttpStatus.CREATED.value(), "Food item created successfully", item.getFoodItemId());
}

@Override
public ResponseObject updateFoodItem(Long id, FoodItemUpdateRequest request) {
    return foodItemRepository
            .findActiveById(id)
            .map(item -> {
                item.setName(request.getName());
                item.setPrice(request.getPrice());
                item.setImageUrl(Optional.ofNullable(request.getImageUrl()).orElse(""));

                if (shouldUpdateQuantity(request)) {
                    int updatedQuantity = item.getQuantityAvailable() + request.getQuantityToAdd();
                    item.setQuantityAvailable(updatedQuantity);
                    item.setPurchasePrice(request.getPurchasePrice());
                    item.setPurchaseDate(LocalDate.now());

                    savePurchaseHistory(item, request.getQuantityToAdd(), request.getPurchasePrice());
                }

                foodItemRepository.save(item);
                return new ResponseObject(
                        HttpStatus.OK.value(),
                        "Food item updated successfully",
                        foodItemMapper.toFoodItemResponse(item));
            })
            .orElseGet(() -> new ResponseObject(HttpStatus.NOT_FOUND.value(), "Food item not found", null));
}

@Override
public ResponseObject deleteFoodItem(Long id) {
    FoodItem item = foodItemRepository
            .findActiveById(id)
            .orElseThrow(() -> new ResourceNotFoundException(FOOD_ITEM_NOT_FOUND + id));

    // Kiểm tra xem FoodItem có đang được sử dụng trong FoodCombo active hay không
    if (foodComboItemRepository.existsByFoodItemInActiveCombos(item)) {
        return new ResponseObject(HttpStatus.BAD_REQUEST.value(), FOOD_ITEM_IN_USE, null);
    }

    // Thực hiện soft delete
    item.setStatus(false);
    foodItemRepository.save(item);
    
        return new ResponseObject(HttpStatus.OK.value(), "Food item deleted successfully", null);
    }

    @Override
    public ResponseObject activateFoodItem(Long id) {
        FoodItem foodItem = foodItemRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found with id: " + id));

        if (Boolean.TRUE.equals(foodItem.getStatus())) {
            return new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Food item is already active", null);
        }

        // Kiểm tra xem tên có bị trùng với item active khác không
        if (foodItemRepository.existsByNameIgnoreCaseAndActive(foodItem.getName())) {
            return new ResponseObject(HttpStatus.CONFLICT.value(), "Cannot activate: A food item with this name already exists", null);
        }

        // Thực hiện activate
        foodItem.setStatus(true);
        foodItemRepository.save(foodItem);
        
        return new ResponseObject(HttpStatus.OK.value(), "Food item activated successfully", foodItemMapper.toFoodItemAdminResponse(foodItem));
    }    // === Helpers ===

    private boolean shouldUpdateQuantity(FoodItemUpdateRequest request) {
        return request.getQuantityToAdd() != null && request.getQuantityToAdd() > 0;
    }

    private boolean shouldSaveInitialHistory(FoodItemRequest request) {
        return request.getQuantityAvailable() != null
                && request.getQuantityAvailable() > 0
                && request.getPurchasePrice() != null
                && request.getPurchasePrice().compareTo(BigDecimal.ZERO) > 0;
    }

    private void savePurchaseHistory(FoodItem item, int quantity, BigDecimal price) {
        FoodItemPurchaseHistory history = FoodItemPurchaseHistory.builder()
                .foodItem(item)
                .quantityAdded(quantity)
                .purchasePrice(price)
                .purchaseDate(LocalDate.now())
                .build();
        foodItemPurchaseHistoryRepository.save(history);
    }
}
