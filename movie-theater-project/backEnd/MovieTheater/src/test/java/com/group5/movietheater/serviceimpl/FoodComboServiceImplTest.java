package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.FoodComboItemRequest;
import com.group5.movietheater.dto.request.FoodComboRequest;
import com.group5.movietheater.dto.response.FoodComboAdminResponse;
import com.group5.movietheater.dto.response.FoodComboDetailAdminResponse;
import com.group5.movietheater.dto.response.FoodComboDetailResponse;
import com.group5.movietheater.dto.response.FoodComboResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.BookingFoodCombo;
import com.group5.movietheater.entity.FoodCombo;
import com.group5.movietheater.entity.FoodComboItem;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.FoodComboMapper;
import com.group5.movietheater.repository.FoodComboItemRepository;
import com.group5.movietheater.repository.FoodComboRepository;
import com.group5.movietheater.repository.FoodItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FoodComboServiceImplTest {

    @Mock
    private FoodComboRepository foodComboRepository;

    @Mock
    private FoodItemRepository foodItemRepository;

    @Mock
    private FoodComboItemRepository foodComboItemRepository;

    @InjectMocks
    private FoodComboServiceImpl foodComboService;

    // Test 1: Combo có limitedQuantity nhưng thiếu quantityAvailable
    @Test
    void testCreateCombo_LimitedButNoQuantity_Returns400() {
        FoodComboRequest request = new FoodComboRequest();
        request.setName("Combo A");
        request.setPrice(new BigDecimal("100.00"));
        request.setLimitedQuantity(true);
        request.setQuantityAvailable(null);
        request.setItems(List.of(new FoodComboItemRequest(1L, 1)));

        ResponseObject response = foodComboService.createCombo(request);

        assertEquals(400, response.getStatusCode());
        assertEquals("Limited combo must have a valid quantity", response.getMessage());
    }

    // Test 2: Combo có limitedQuantity nhưng quantityAvailable < 1
    @Test
    void testCreateCombo_LimitedQuantityInvalidValue_Returns400() {
        FoodComboRequest request = new FoodComboRequest();
        request.setName("Combo B");
        request.setPrice(new BigDecimal("100.00"));
        request.setLimitedQuantity(true);
        request.setQuantityAvailable(0);
        request.setItems(List.of(new FoodComboItemRequest(1L, 2)));

        ResponseObject response = foodComboService.createCombo(request);

        assertEquals(400, response.getStatusCode());
        assertEquals("Limited combo must have a valid quantity", response.getMessage());
    }



     @Test
     void testCalculateComboPrice_NullRequestPrice_ShouldCalculate95Percent() {
         FoodComboRequest request = new FoodComboRequest();
         request.setPrice(null);

         FoodItem item = new FoodItem();
         item.setPrice(BigDecimal.valueOf(100));

         FoodComboItem comboItem = FoodComboItem.builder()
                 .foodItem(item)
                 .quantity(2)
                 .build();

         BigDecimal result = invokeCalculateComboPrice(request, List.of(comboItem));
         assertEquals(BigDecimal.valueOf(190.00).setScale(2, RoundingMode.HALF_UP), result);
     }

     @Test
     void testCalculateComboPrice_ZeroRequestPrice_ShouldCalculate95Percent() {
         FoodComboRequest request = new FoodComboRequest();
         request.setPrice(BigDecimal.ZERO);

         FoodItem item = new FoodItem();
         item.setPrice(BigDecimal.valueOf(50));

         FoodComboItem comboItem = FoodComboItem.builder()
                 .foodItem(item)
                 .quantity(2)
                 .build();

         BigDecimal result = invokeCalculateComboPrice(request, List.of(comboItem));
         assertEquals(BigDecimal.valueOf(95.00).setScale(2, RoundingMode.HALF_UP), result);
     }

     @Test
     void testResolveDescription_KeepCustomDescription() {
         FoodItem item = new FoodItem();
         item.setName("Pizza");

         FoodComboItem comboItem = FoodComboItem.builder()
                 .foodItem(item)
                 .quantity(1)
                 .build();

         String desc = invokeResolveDescription("Custom Description", List.of(comboItem));
         assertEquals("Custom Description", desc);
     }

     private BigDecimal invokeCalculateComboPrice(FoodComboRequest request, List<FoodComboItem> items) {
         try {
             Method method = FoodComboServiceImpl.class
                     .getDeclaredMethod("calculateComboPrice", FoodComboRequest.class, List.class);
             method.setAccessible(true);
             return (BigDecimal) method.invoke(foodComboService, request, items);
         } catch (Exception e) {
             throw new RuntimeException("Failed to invoke calculateComboPrice", e);
         }
     }

     @SuppressWarnings("unchecked")
     private String invokeResolveDescription(String desc, List<FoodComboItem> items) {
         try {
             Method method = FoodComboServiceImpl.class
                     .getDeclaredMethod("resolveDescription", String.class, List.class);
             method.setAccessible(true);
             return (String) method.invoke(foodComboService, desc, items);
         } catch (Exception e) {
             throw new RuntimeException("Failed to invoke resolveDescription", e);
         }
     }

    @Test
    void testCreateCombo_NameExists_Returns409() {
        FoodComboRequest request = new FoodComboRequest();
        request.setName("Combo C");
        request.setLimitedQuantity(false);
        request.setItems(List.of(new FoodComboItemRequest(1L, 1)));
        when(foodComboRepository.existsByNameIgnoreCaseAndActive("Combo C")).thenReturn(true);
        ResponseObject response = foodComboService.createCombo(request);
        assertEquals(409, response.getStatusCode());
        assertEquals("Combo name already exists", response.getMessage());
    }

    @Test
    void testCreateCombo_FoodItemNotFound_ThrowsException() {
        FoodComboRequest request = new FoodComboRequest();
        request.setName("Combo D");
        request.setLimitedQuantity(false);
        request.setItems(List.of(new FoodComboItemRequest(99L, 1)));
        when(foodComboRepository.existsByNameIgnoreCaseAndActive(any())).thenReturn(false);
        when(foodItemRepository.findActiveById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> foodComboService.createCombo(request));
    }

    @Test
    void testCreateCombo_Success_WithDescriptionNull() {
        FoodComboRequest request = new FoodComboRequest();
        request.setName("Combo E");
        request.setLimitedQuantity(false);
        request.setDescription(null);
        request.setItems(List.of(new FoodComboItemRequest(1L, 2)));
        FoodItem foodItem = new FoodItem();
        foodItem.setName("Coke");
        foodItem.setPrice(BigDecimal.TEN);
        foodItem.setStatus(true);
        when(foodComboRepository.existsByNameIgnoreCaseAndActive(any())).thenReturn(false);
        when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(foodItem));
        when(foodComboRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(foodComboItemRepository.saveAll(any())).thenReturn(null);
        ResponseObject response = foodComboService.createCombo(request);
        assertEquals(201, response.getStatusCode());
        assertEquals("Food combo created successfully", response.getMessage());
    }

    @Test
    void testCreateCombo_Success_WithDescriptionString() {
        FoodComboRequest request = new FoodComboRequest();
        request.setName("Combo F");
        request.setLimitedQuantity(false);
        request.setDescription("string");
        request.setItems(List.of(new FoodComboItemRequest(1L, 2)));
        FoodItem foodItem = new FoodItem();
        foodItem.setName("Pepsi");
        foodItem.setPrice(BigDecimal.TEN);
        foodItem.setStatus(true);
        when(foodComboRepository.existsByNameIgnoreCaseAndActive(any())).thenReturn(false);
        when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(foodItem));
        when(foodComboRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(foodComboItemRepository.saveAll(any())).thenReturn(null);
        ResponseObject response = foodComboService.createCombo(request);
        assertEquals(201, response.getStatusCode());
    }

    @Test
    void testCreateCombo_Success_WithDescriptionCustom() {
        FoodComboRequest request = new FoodComboRequest();
        request.setName("Combo G");
        request.setLimitedQuantity(false);
        request.setDescription("Special combo");
        request.setItems(List.of(new FoodComboItemRequest(1L, 2)));
        FoodItem foodItem = new FoodItem();
        foodItem.setName("Fanta");
        foodItem.setPrice(BigDecimal.TEN);
        foodItem.setStatus(true);
        when(foodComboRepository.existsByNameIgnoreCaseAndActive(any())).thenReturn(false);
        when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(foodItem));
        when(foodComboRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(foodComboItemRepository.saveAll(any())).thenReturn(null);
        ResponseObject response = foodComboService.createCombo(request);
        assertEquals(201, response.getStatusCode());
        assertEquals("Food combo created successfully", response.getMessage());
    }

    @Test
    void testGetAllCombos_Empty() {
        when(foodComboRepository.findAllActive()).thenReturn(Collections.emptyList());
        ResponseObject response = foodComboService.getAllCombos();
        assertEquals(200, response.getStatusCode());
        assertTrue(((List<?>)response.getData()).isEmpty());
    }

    @Test
    void testGetAllCombos_HasData() {
        FoodCombo combo = new FoodCombo();
        combo.setStatus(true);
        when(foodComboRepository.findAllActive()).thenReturn(List.of(combo));
        try (MockedStatic<FoodComboMapper> mapper = mockStatic(FoodComboMapper.class)) {
            mapper.when(() -> FoodComboMapper.toFoodComboResponse(any())).thenReturn(new FoodComboResponse());
            ResponseObject response = foodComboService.getAllCombos();
            assertEquals(200, response.getStatusCode());
        }
    }

    @Test
    void testGetAllCombosForAdmin_Empty() {
        when(foodComboRepository.findAll()).thenReturn(Collections.emptyList());
        ResponseObject response = foodComboService.getAllCombosForAdmin();
        assertEquals(200, response.getStatusCode());
        assertTrue(((List<?>)response.getData()).isEmpty());
    }

    @Test
    void testGetAllCombosForAdmin_HasData() {
        FoodCombo combo = new FoodCombo();
        when(foodComboRepository.findAll()).thenReturn(List.of(combo));
        try (MockedStatic<FoodComboMapper> mapper = mockStatic(FoodComboMapper.class)) {
            mapper.when(() -> FoodComboMapper.toFoodComboAdminResponse(any())).thenReturn(new FoodComboAdminResponse());
            ResponseObject response = foodComboService.getAllCombosForAdmin();
            assertEquals(200, response.getStatusCode());
        }
    }

    @Test
    void testUpdateCombo_NotFound() {
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.empty());
        FoodComboRequest req = new FoodComboRequest();
        assertThrows(ResourceNotFoundException.class, () -> foodComboService.updateCombo(1L, req));
    }

    @Test
    void testUpdateCombo_FoodItemNotFound() {
        FoodCombo combo = new FoodCombo();
        combo.setItems(new ArrayList<>());
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.of(combo));
        FoodComboRequest req = new FoodComboRequest();
        req.setItems(List.of(new FoodComboItemRequest(99L, 1)));
        when(foodItemRepository.findActiveById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> foodComboService.updateCombo(1L, req));
    }

    @Test
    void testUpdateCombo_Success() {
        FoodCombo combo = new FoodCombo();
        combo.setItems(new ArrayList<>());
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.of(combo));
        when(foodComboRepository.save(any())).thenReturn(combo);
        when(foodComboItemRepository.saveAll(any())).thenReturn(null);
        when(foodItemRepository.findActiveById(any())).thenReturn(Optional.of(new FoodItem()));
        FoodComboRequest req = new FoodComboRequest();
        req.setItems(List.of(new FoodComboItemRequest(1L, 2)));
        try (MockedStatic<FoodComboMapper> mapper = mockStatic(FoodComboMapper.class)) {
            mapper.when(() -> FoodComboMapper.toFoodComboDetailResponse(any())).thenReturn(new FoodComboDetailResponse());
            ResponseObject response = foodComboService.updateCombo(1L, req);
            assertEquals(200, response.getStatusCode());
        }
    }

    @Test
    void testDeleteCombo_NotFound() {
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> foodComboService.deleteCombo(1L));
    }

    @Test
    void testDeleteCombo_HasBookings() {
        FoodCombo combo = new FoodCombo();
        combo.setItems(new ArrayList<>());
        combo.setBookings(List.of(new BookingFoodCombo()));
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.of(combo));
        ResponseObject response = foodComboService.deleteCombo(1L);
        assertEquals(400, response.getStatusCode());
        assertEquals("Cannot delete combo because it has associated bookings", response.getMessage());
    }

    @Test
    void testDeleteCombo_Success() {
        FoodCombo combo = new FoodCombo();
        combo.setItems(new ArrayList<>());
        combo.setBookings(new ArrayList<>());
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.of(combo));
        when(foodComboRepository.save(any())).thenReturn(combo);
        ResponseObject response = foodComboService.deleteCombo(1L);
        assertEquals(200, response.getStatusCode());
        assertEquals("Food combo deleted successfully", response.getMessage());
    }

    @Test
    void testGetComboById_NotFound() {
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> foodComboService.getComboById(1L));
    }

    @Test
    void testGetComboById_Success() {
        FoodCombo combo = new FoodCombo();
        when(foodComboRepository.findActiveById(1L)).thenReturn(Optional.of(combo));
        try (MockedStatic<FoodComboMapper> mapper = mockStatic(FoodComboMapper.class)) {
            mapper.when(() -> FoodComboMapper.toFoodComboDetailResponse(any())).thenReturn(new FoodComboDetailResponse());
            ResponseObject response = foodComboService.getComboById(1L);
            assertEquals(200, response.getStatusCode());
        }
    }

    @Test
    void testGetComboByIdForAdmin_NotFound() {
        when(foodComboRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> foodComboService.getComboByIdForAdmin(1L));
    }

    @Test
    void testGetComboByIdForAdmin_Success() {
        FoodCombo combo = new FoodCombo();
        when(foodComboRepository.findById(1L)).thenReturn(Optional.of(combo));
        try (MockedStatic<FoodComboMapper> mapper = mockStatic(FoodComboMapper.class)) {
            mapper.when(() -> FoodComboMapper.toFoodComboDetailAdminResponse(any())).thenReturn(new FoodComboDetailAdminResponse());
            ResponseObject response = foodComboService.getComboByIdForAdmin(1L);
            assertEquals(200, response.getStatusCode());
        }
    }

    @Test
    void testActivateCombo_NotFound() {
        when(foodComboRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> foodComboService.activateCombo(1L));
    }

    @Test
    void testActivateCombo_AlreadyActive() {
        FoodCombo combo = new FoodCombo();
        combo.setStatus(true);
        when(foodComboRepository.findById(1L)).thenReturn(Optional.of(combo));
        ResponseObject response = foodComboService.activateCombo(1L);
        assertEquals(400, response.getStatusCode());
        assertEquals("Food combo is already active", response.getMessage());
    }

    @Test
    void testActivateCombo_NameConflict() {
        FoodCombo combo = new FoodCombo();
        combo.setStatus(false);
        combo.setName("Combo X");
        when(foodComboRepository.findById(1L)).thenReturn(Optional.of(combo));
        when(foodComboRepository.existsByNameIgnoreCaseAndActive("Combo X")).thenReturn(true);
        ResponseObject response = foodComboService.activateCombo(1L);
        assertEquals(409, response.getStatusCode());
        assertEquals("Cannot activate: A food combo with this name already exists", response.getMessage());
    }

    @Test
    void testActivateCombo_FoodItemNotActive() {
        FoodCombo combo = new FoodCombo();
        combo.setStatus(false);
        combo.setName("Combo Y");
        FoodItem foodItem = new FoodItem();
        foodItem.setStatus(false);
        foodItem.setName("Coke");
        FoodComboItem comboItem = new FoodComboItem();
        comboItem.setFoodItem(foodItem);
        combo.setItems(List.of(comboItem));
        when(foodComboRepository.findById(1L)).thenReturn(Optional.of(combo));
        when(foodComboRepository.existsByNameIgnoreCaseAndActive("Combo Y")).thenReturn(false);
        ResponseObject response = foodComboService.activateCombo(1L);
        assertEquals(400, response.getStatusCode());
        assertTrue(response.getMessage().contains("is not active"));
    }

    @Test
    void testActivateCombo_Success() {
        FoodCombo combo = new FoodCombo();
        combo.setStatus(false);
        combo.setName("Combo Z");
        FoodItem foodItem = new FoodItem();
        foodItem.setStatus(true);
        foodItem.setName("Pepsi");
        FoodComboItem comboItem = new FoodComboItem();
        comboItem.setFoodItem(foodItem);
        combo.setItems(List.of(comboItem));
        when(foodComboRepository.findById(1L)).thenReturn(Optional.of(combo));
        when(foodComboRepository.existsByNameIgnoreCaseAndActive("Combo Z")).thenReturn(false);
        when(foodComboRepository.save(any())).thenReturn(combo);
        try (MockedStatic<FoodComboMapper> mapper = mockStatic(FoodComboMapper.class)) {
            mapper.when(() -> FoodComboMapper.toFoodComboDetailAdminResponse(any())).thenReturn(new FoodComboDetailAdminResponse());
            ResponseObject response = foodComboService.activateCombo(1L);
            assertEquals(200, response.getStatusCode());
            assertEquals("Food combo activated successfully", response.getMessage());
        }
    }
}
