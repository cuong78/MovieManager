package com.group5.movietheater.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodCombo;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.FoodItemMapper;
import com.group5.movietheater.repository.FoodComboItemRepository;
import com.group5.movietheater.repository.FoodItemPurchaseHistoryRepository;
import com.group5.movietheater.repository.FoodItemRepository;
import com.group5.movietheater.repository.FoodComboRepository;

/**
 * Test class để kiểm tra soft delete functionality cho FoodItem và FoodCombo
 */
@ExtendWith(MockitoExtension.class)
public class SoftDeleteTest {

    @InjectMocks
    private FoodItemServiceImpl foodItemService;
    
    @InjectMocks 
    private FoodComboServiceImpl foodComboService;

    @Mock
    private FoodItemRepository foodItemRepository;
    
    @Mock
    private FoodComboRepository foodComboRepository;
    
    @Mock
    private FoodComboItemRepository foodComboItemRepository;
    
    @Mock
    private FoodItemPurchaseHistoryRepository foodItemPurchaseHistoryRepository;
    
    @Mock
    private FoodItemMapper foodItemMapper;

    /**
     * Test soft delete cho FoodItem
     */
    @Test
    void testFoodItem_SoftDelete_Success() {
        // Given
        Long itemId = 1L;
        FoodItem foodItem = new FoodItem();
        foodItem.setFoodItemId(itemId);
        foodItem.setName("Test Item");
        foodItem.setStatus(true);

        when(foodItemRepository.findActiveById(itemId)).thenReturn(Optional.of(foodItem));
        when(foodComboItemRepository.existsByFoodItemInActiveCombos(foodItem)).thenReturn(false);
        when(foodItemRepository.save(any(FoodItem.class))).thenReturn(foodItem);

        // When
        ResponseObject response = foodItemService.deleteFoodItem(itemId);

        // Then
        assertEquals(200, response.getStatusCode());
        assertEquals("Food item deleted successfully", response.getMessage());
        
        // Verify that status was set to false (soft delete)
        verify(foodItemRepository).save(argThat(item -> 
            item.getFoodItemId().equals(itemId) && !item.getStatus()
        ));
        
        // Verify that hard delete was NOT called
        verify(foodItemRepository, never()).delete(any());
    }

    /**
     * Test soft delete cho FoodCombo
     */
    @Test
    void testFoodCombo_SoftDelete_Success() {
        // Given
        Long comboId = 1L;
        FoodCombo foodCombo = new FoodCombo();
        foodCombo.setFoodComboId(comboId);
        foodCombo.setName("Test Combo");
        foodCombo.setStatus(true);
        foodCombo.setBookings(List.of()); // No bookings

        when(foodComboRepository.findActiveById(comboId)).thenReturn(Optional.of(foodCombo));
        when(foodComboRepository.save(any(FoodCombo.class))).thenReturn(foodCombo);

        // When
        ResponseObject response = foodComboService.deleteCombo(comboId);

        // Then
        assertEquals(200, response.getStatusCode());
        assertEquals("Food combo deleted successfully", response.getMessage());
        
        // Verify that status was set to false (soft delete)
        verify(foodComboRepository).save(argThat(combo -> 
            combo.getFoodComboId().equals(comboId) && !combo.getStatus()
        ));
        
        // Verify that hard delete was NOT called
        verify(foodComboRepository, never()).delete(any());
    }

    /**
     * Test FoodItem không thể xóa mềm khi đang được sử dụng trong active combo
     */
    @Test
    void testFoodItem_CannotSoftDelete_WhenUsedInActiveCombo() {
        // Given
        Long itemId = 1L;
        FoodItem foodItem = new FoodItem();
        foodItem.setFoodItemId(itemId);
        foodItem.setName("Used Item");
        foodItem.setStatus(true);

        when(foodItemRepository.findActiveById(itemId)).thenReturn(Optional.of(foodItem));
        when(foodComboItemRepository.existsByFoodItemInActiveCombos(foodItem)).thenReturn(true);

        // When
        ResponseObject response = foodItemService.deleteFoodItem(itemId);

        // Then
        assertEquals(400, response.getStatusCode());
        assertEquals("Cannot delete food item. It is used in one or more combos.", response.getMessage());
        
        // Verify that save was NOT called
        verify(foodItemRepository, never()).save(any());
        verify(foodItemRepository, never()).delete(any());
    }

    /**
     * Test getAllFoodItems chỉ trả về items có status = true
     */
    @Test
    void testGetAllFoodItems_OnlyReturnsActiveItems() {
        // Given
        FoodItem activeItem = new FoodItem();
        activeItem.setFoodItemId(1L);
        activeItem.setStatus(true);
        
        when(foodItemRepository.findAllActive()).thenReturn(List.of(activeItem));
        when(foodItemMapper.toFoodItemResponse(any())).thenReturn(null); // Mock mapper

        // When
        ResponseObject response = foodItemService.getAllFoodItems();

        // Then
        assertEquals(200, response.getStatusCode());
        verify(foodItemRepository).findAllActive();
        verify(foodItemRepository, never()).findAll(); // Should not call findAll
    }

    /**
     * Test getAllCombos chỉ trả về combos có status = true
     */
    @Test
    void testGetAllCombos_OnlyReturnsActiveCombos() {
        // Given
        when(foodComboRepository.findAllActive()).thenReturn(List.of());

        // When
        ResponseObject response = foodComboService.getAllCombos();

        // Then
        assertEquals(200, response.getStatusCode());
        verify(foodComboRepository).findAllActive();
        verify(foodComboRepository, never()).findAll(); // Should not call findAll
    }

    /**
     * Test getFoodItemById với item đã bị soft delete
     */
    @Test
    void testGetFoodItemById_SoftDeletedItem_ThrowsException() {
        // Given
        Long itemId = 1L;
        when(foodItemRepository.findActiveById(itemId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> foodItemService.getFoodItemById(itemId)
        );
        
        assertTrue(exception.getMessage().contains("Food item not found with id: " + itemId));
    }

    /**
     * Test getComboById với combo đã bị soft delete
     */
    @Test
    void testGetComboById_SoftDeletedCombo_ThrowsException() {
        // Given
        Long comboId = 1L;
        when(foodComboRepository.findActiveById(comboId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> foodComboService.getComboById(comboId)
        );
        
        assertTrue(exception.getMessage().contains("Food combo not found with id: " + comboId));
    }
}
