package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.group5.movietheater.dto.request.FoodComboItemRequest;
import com.group5.movietheater.dto.request.FoodComboRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.FoodCombo;
import com.group5.movietheater.entity.FoodComboItem;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.FoodComboMapper;
import com.group5.movietheater.repository.FoodComboItemRepository;
import com.group5.movietheater.repository.FoodComboRepository;
import com.group5.movietheater.repository.FoodItemRepository;
import com.group5.movietheater.service.FoodComboService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodComboServiceImpl implements FoodComboService {

    // Constants
    private static final String COMBO_SEPARATOR = " + ";
    private static final String SPACE = " ";
    private static final String EMPTY_STRING = "";
    private static final String DEFAULT_DESCRIPTION_PLACEHOLDER = "string";
    private static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.95);
    private static final int MIN_QUANTITY = 1;

    // HTTP Status codes
    private static final int HTTP_OK = 200;
    private static final int HTTP_CREATED = 201;
    private static final int HTTP_BAD_REQUEST = 400;
    private static final int HTTP_CONFLICT = 409;

    private final FoodComboRepository foodComboRepository;
    private final FoodItemRepository foodItemRepository;
    private final FoodComboItemRepository foodComboItemRepository;

    @Override
    public ResponseObject createCombo(FoodComboRequest request) {
        if (isLimitedWithoutQuantity(request)) {
            return new ResponseObject(HTTP_BAD_REQUEST, "Limited combo must have a valid quantity", null);
        }

        if (foodComboRepository.existsByNameIgnoreCaseAndActive(request.getName())) {
            return new ResponseObject(HTTP_CONFLICT, "Combo name already exists", null);
        }

        List<FoodComboItem> items = mapToComboItems(request.getItems());
        FoodCombo combo = buildComboFromRequest(request);
        combo.setStatus(true); // Set status to active by default
        combo = foodComboRepository.save(combo);

        setComboForItems(items, combo);
        foodComboItemRepository.saveAll(items);

        combo.setPrice(calculateComboPrice(request, items));
        combo.setDescription(resolveDescription(request.getDescription(), items));
        combo.setItems(items);
        foodComboRepository.save(combo);

        return new ResponseObject(HTTP_CREATED, "Food combo created successfully", FoodComboMapper.toFoodComboResponse(combo));
    }

    @Override
    public ResponseObject getAllCombos() {
        var combos = foodComboRepository.findAllActive().stream()
                .map(FoodComboMapper::toFoodComboResponse)
                .toList();

        return new ResponseObject(HTTP_OK, "Food combos retrieved successfully", combos);
    }

    @Override
    public ResponseObject getAllCombosForAdmin() {
        var combos = foodComboRepository.findAll().stream()
                .map(FoodComboMapper::toFoodComboAdminResponse)
                .toList();

        return new ResponseObject(HTTP_OK, "All food combos retrieved successfully for admin", combos);
    }

    @Override
    @Transactional
    public ResponseObject updateCombo(Long id, FoodComboRequest request) {
        FoodCombo combo = foodComboRepository
                .findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Combo not found with id: " + id));

        updateComboFields(combo, request);
        foodComboItemRepository.deleteAll(combo.getItems());

        List<FoodComboItem> newItems = createUpdatedComboItems(request.getItems(), combo);
        foodComboItemRepository.saveAll(newItems);

        combo.setItems(newItems);
        combo.setDescription(resolveDescription(request.getDescription(), newItems));
        combo.setPrice(calculateComboPrice(request, newItems));
        foodComboRepository.save(combo);

        return new ResponseObject(HTTP_OK, "Combo updated successfully", FoodComboMapper.toFoodComboDetailResponse(combo));
    }

    @Override
    @SuppressWarnings("PMD.AvoidDuplicateLiterals")
    public ResponseObject deleteCombo(Long id) {
        FoodCombo combo = foodComboRepository
                .findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food combo not found with id: " + id));

        if (!combo.getBookings().isEmpty()) {
            return new ResponseObject(HTTP_BAD_REQUEST, "Cannot delete combo because it has associated bookings", null);
        }

        // Thực hiện soft delete
        combo.setStatus(false);
        foodComboRepository.save(combo);
        
        return new ResponseObject(HTTP_OK, "Food combo deleted successfully", null);
    }

    @Override
    public ResponseObject getComboById(Long id) {
        FoodCombo combo = foodComboRepository
                .findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food combo not found with id: " + id));

        return new ResponseObject(HTTP_OK, "Combo fetched successfully", FoodComboMapper.toFoodComboDetailResponse(combo));
    }

    @Override
    public ResponseObject getComboByIdForAdmin(Long id) {
        FoodCombo combo = foodComboRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food combo not found with id: " + id));

        return new ResponseObject(HTTP_OK, "Combo fetched successfully for admin", FoodComboMapper.toFoodComboDetailAdminResponse(combo));
    }

    @Override
    public ResponseObject activateCombo(Long id) {
        FoodCombo combo = foodComboRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food combo not found with id: " + id));

        if (Boolean.TRUE.equals(combo.getStatus())) {
            return new ResponseObject(HTTP_BAD_REQUEST, "Food combo is already active", null);
        }

        // Kiểm tra xem tên có bị trùng với combo active khác không
        if (foodComboRepository.existsByNameIgnoreCaseAndActive(combo.getName())) {
            return new ResponseObject(HTTP_CONFLICT, "Cannot activate: A food combo with this name already exists", null);
        }

        // Kiểm tra xem tất cả food items trong combo có còn active không
        List<FoodComboItem> items = combo.getItems();
        for (FoodComboItem item : items) {
            if (!Boolean.TRUE.equals(item.getFoodItem().getStatus())) {
                return new ResponseObject(HTTP_BAD_REQUEST, 
                    "Cannot activate combo: Food item '" + item.getFoodItem().getName() + "' is not active", null);
            }
        }

        // Thực hiện activate
        combo.setStatus(true);
        foodComboRepository.save(combo);
        
        return new ResponseObject(HTTP_OK, "Food combo activated successfully", FoodComboMapper.toFoodComboDetailAdminResponse(combo));
    }

    // ======== PRIVATE METHODS ========

    private boolean isLimitedWithoutQuantity(FoodComboRequest req) {
        return req.isLimitedQuantity() && (req.getQuantityAvailable() == null || req.getQuantityAvailable() < MIN_QUANTITY);
    }

    private List<FoodComboItem> mapToComboItems(List<FoodComboItemRequest> itemRequests) {
        return itemRequests.stream()
                .map(this::createComboItem)
                .toList();
    }

    private FoodComboItem createComboItem(FoodComboItemRequest req) {
        FoodItem foodItem = foodItemRepository
                .findActiveById(req.getFoodItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found: " + req.getFoodItemId()));
        return FoodComboItem.builder()
                .foodItem(foodItem)
                .quantity(req.getQuantity())
                .build();
    }

    private void setComboForItems(List<FoodComboItem> items, FoodCombo combo) {
        items.forEach(item -> item.setCombo(combo));
    }

    private FoodCombo buildComboFromRequest(FoodComboRequest req) {
        return FoodCombo.builder()
                .name(req.getName())
                .limitedQuantity(req.isLimitedQuantity())
                .quantityAvailable(req.isLimitedQuantity() ? req.getQuantityAvailable() : null)
                .imageUrl(Optional.ofNullable(req.getImageUrl()).orElse(EMPTY_STRING))
                .price(BigDecimal.ZERO)
                .description(EMPTY_STRING)
                .build();
    }

    private void updateComboFields(FoodCombo combo, FoodComboRequest request) {
        combo.setName(request.getName());
        combo.setPrice(request.getPrice());
        combo.setLimitedQuantity(request.isLimitedQuantity());
        combo.setQuantityAvailable(request.isLimitedQuantity() ? request.getQuantityAvailable() : null);
        combo.setImageUrl(request.getImageUrl() == null ? EMPTY_STRING : request.getImageUrl());
    }

    /**
     * Create updated combo items using stream operations to avoid object instantiation in loops
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private List<FoodComboItem> createUpdatedComboItems(List<FoodComboItemRequest> itemRequests, FoodCombo combo) {
        return itemRequests.stream()
                .map(itemReq -> createUpdatedComboItem(itemReq, combo))
                .collect(Collectors.toCollection(() -> new ArrayList<>(itemRequests.size())));
    }

    /**
     * Helper method to create a single updated combo item
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private FoodComboItem createUpdatedComboItem(FoodComboItemRequest itemReq, FoodCombo combo) {
        FoodItem foodItem = foodItemRepository
                .findActiveById(itemReq.getFoodItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Food item not found: " + itemReq.getFoodItemId()));

        FoodComboItem comboItem = new FoodComboItem();
        comboItem.setCombo(combo);
        comboItem.setFoodItem(foodItem);
        comboItem.setQuantity(itemReq.getQuantity());
        return comboItem;
    }

    /**
     * Resolve description using efficient string validation
     * Fixes: InefficientEmptyStringCheck
     */
    private String resolveDescription(String desc, List<FoodComboItem> items) {
        // Fix: Use StringUtils.hasText for efficient string validation
        if (!StringUtils.hasText(desc) || DEFAULT_DESCRIPTION_PLACEHOLDER.equalsIgnoreCase(desc)) {
            return generateDescriptionFromItems(items);
        }
        return desc.trim();
    }

    /**
     * Generate description from combo items
     */
    private String generateDescriptionFromItems(List<FoodComboItem> items) {
        return items.stream()
                .collect(Collectors.toMap(
                        item -> item.getFoodItem().getName(),
                        FoodComboItem::getQuantity,
                        Integer::sum,
                        LinkedHashMap::new))
                .entrySet()
                .stream()
                .map(entry -> entry.getValue() + SPACE + entry.getKey())
                .collect(Collectors.joining(COMBO_SEPARATOR));
    }

    private BigDecimal calculateComboPrice(FoodComboRequest req, List<FoodComboItem> items) {
        BigDecimal total = items.stream()
                .map(item -> {
                    BigDecimal price = item.getFoodItem().getPrice();
                    return price != null ? price.multiply(BigDecimal.valueOf(item.getQuantity())) : BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return req.getPrice() == null || req.getPrice().compareTo(BigDecimal.ZERO) <= 0
                ? total.multiply(DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP)
                : req.getPrice();
    }
}