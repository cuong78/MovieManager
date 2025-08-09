package com.group5.movietheater.serviceimpl;


 import com.group5.movietheater.dto.request.FoodItemRequest;
 import com.group5.movietheater.dto.request.FoodItemUpdateRequest;
 import com.group5.movietheater.dto.response.FoodItemResponse;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.entity.FoodItem;
 import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
 import com.group5.movietheater.mapper.FoodItemMapper;
 import com.group5.movietheater.repository.FoodComboItemRepository;
 import com.group5.movietheater.repository.FoodItemPurchaseHistoryRepository;
 import com.group5.movietheater.repository.FoodItemRepository;
 import org.junit.jupiter.api.Test;
 import org.junit.jupiter.api.extension.ExtendWith;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.Spy;
 import org.mockito.junit.jupiter.MockitoExtension;

 import java.math.BigDecimal;
 import java.util.Collections;
 import java.util.List;
 import java.util.Optional;

 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.Mockito.*;

 @ExtendWith(MockitoExtension.class)
 public class FoodItemServiceImplTest {

    @InjectMocks
    private FoodItemServiceImpl  foodItemService;

    @Mock
    private FoodItemRepository foodItemRepository;

    @Mock
    private FoodComboItemRepository foodComboItemRepository;

    @Mock
    private FoodItemPurchaseHistoryRepository foodItemPurchaseHistoryRepository;

    @Spy // vì FoodItemMapper là class thường, không interface
    private FoodItemMapper foodItemMapper;


     @Test
     void testShouldSaveInitialHistory_QuantityNull() {
         FoodItemRequest request = new FoodItemRequest();
         request.setQuantityAvailable(null);
         request.setPurchasePrice(BigDecimal.TEN);

         boolean result = invokeShouldSaveInitialHistory(request);
         assertFalse(result);
     }

     @Test
     void testShouldSaveInitialHistory_Valid() {
         FoodItemRequest request = new FoodItemRequest();
         request.setQuantityAvailable(5);
         request.setPurchasePrice(BigDecimal.valueOf(10000));

         boolean result = invokeShouldSaveInitialHistory(request);
         assertTrue(result);
     }

     @Test
     void testShouldUpdateQuantity_Null() {
         FoodItemUpdateRequest request = new FoodItemUpdateRequest();
         request.setQuantityToAdd(null);

         boolean result = invokeShouldUpdateQuantity(request);
         assertFalse(result);
     }

     @Test
     void testShouldUpdateQuantity_Zero() {
         FoodItemUpdateRequest request = new FoodItemUpdateRequest();
         request.setQuantityToAdd(0);

         boolean result = invokeShouldUpdateQuantity(request);
         assertFalse(result);
     }

     @Test
     void testShouldUpdateQuantity_Valid() {
         FoodItemUpdateRequest request = new FoodItemUpdateRequest();
         request.setQuantityToAdd(3);

         boolean result = invokeShouldUpdateQuantity(request);
         assertTrue(result);
     }

     @Test
     void testCreateFoodItem_NameExists() {
         FoodItemRequest request = new FoodItemRequest();
         request.setName("Coke");
         when(foodItemRepository.existsByNameIgnoreCaseAndActive("Coke")).thenReturn(true);
         ResponseObject res = foodItemService.createFoodItem(request);
         assertEquals(400, res.getStatusCode());
         assertEquals("Food item name already exists", res.getMessage());
     }

     @Test
     void testCreateFoodItem_SaveWithHistory() {
         FoodItemRequest request = new FoodItemRequest();
         request.setName("Pepsi");
         request.setPrice(BigDecimal.TEN);
         request.setQuantityAvailable(5);
         request.setImageUrl(null);
         request.setPurchasePrice(BigDecimal.valueOf(10000));
         when(foodItemRepository.existsByNameIgnoreCaseAndActive("Pepsi")).thenReturn(false);
         when(foodItemRepository.save(any())).thenAnswer(i -> i.getArgument(0));
         ResponseObject res = foodItemService.createFoodItem(request);
         assertEquals(201, res.getStatusCode());
         assertEquals("Food item created successfully", res.getMessage());
         verify(foodItemPurchaseHistoryRepository).save(any());
     }

     @Test
     void testCreateFoodItem_SaveWithoutHistory() {
         FoodItemRequest request = new FoodItemRequest();
         request.setName("Sprite");
         request.setPrice(BigDecimal.TEN);
         request.setQuantityAvailable(0);
         request.setPurchasePrice(BigDecimal.ZERO);
         when(foodItemRepository.existsByNameIgnoreCaseAndActive("Sprite")).thenReturn(false);
         when(foodItemRepository.save(any())).thenAnswer(i -> i.getArgument(0));
         ResponseObject res = foodItemService.createFoodItem(request);
         assertEquals(201, res.getStatusCode());
         verify(foodItemPurchaseHistoryRepository, never()).save(any());
     }

     @Test
     void testUpdateFoodItem_NotFound() {
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.empty());
         FoodItemUpdateRequest req = new FoodItemUpdateRequest();
         ResponseObject res = foodItemService.updateFoodItem(1L, req);
         assertEquals(404, res.getStatusCode());
         assertEquals("Food item not found", res.getMessage());
     }

     @Test
     void testUpdateFoodItem_NoQuantityUpdate() {
         FoodItem item = new FoodItem();
         item.setQuantityAvailable(10);
         item.setStatus(true);
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(item));
         when(foodItemRepository.save(any())).thenReturn(item);
         FoodItemUpdateRequest req = new FoodItemUpdateRequest();
         req.setName("Fanta");
         req.setPrice(BigDecimal.ONE);
         req.setImageUrl(null);
         req.setQuantityToAdd(0);
         ResponseObject res = foodItemService.updateFoodItem(1L, req);
         assertEquals(200, res.getStatusCode());
         assertEquals("Food item updated successfully", res.getMessage());
         verify(foodItemPurchaseHistoryRepository, never()).save(any());
     }

     @Test
     void testUpdateFoodItem_WithQuantityUpdate() {
         FoodItem item = new FoodItem();
         item.setQuantityAvailable(10);
         item.setStatus(true);
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(item));
         when(foodItemRepository.save(any())).thenReturn(item);
         FoodItemUpdateRequest req = new FoodItemUpdateRequest();
         req.setName("Fanta");
         req.setPrice(BigDecimal.ONE);
         req.setImageUrl(null);
         req.setQuantityToAdd(5);
         req.setPurchasePrice(BigDecimal.valueOf(5000));
         ResponseObject res = foodItemService.updateFoodItem(1L, req);
         assertEquals(200, res.getStatusCode());
         verify(foodItemPurchaseHistoryRepository).save(any());
     }

     @Test
     void testDeleteFoodItem_NotFound() {
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> foodItemService.deleteFoodItem(1L));
     }

     @Test
     void testDeleteFoodItem_InUse() {
         FoodItem item = new FoodItem();
         item.setStatus(true);
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(item));
         when(foodComboItemRepository.existsByFoodItemInActiveCombos(item)).thenReturn(true);
         ResponseObject res = foodItemService.deleteFoodItem(1L);
         assertEquals(400, res.getStatusCode());
         assertEquals("Cannot delete food item. It is used in one or more combos.", res.getMessage());
     }

     @Test
     void testDeleteFoodItem_Success() {
         FoodItem item = new FoodItem();
         item.setStatus(true);
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(item));
         when(foodComboItemRepository.existsByFoodItemInActiveCombos(item)).thenReturn(false);
         when(foodItemRepository.save(any())).thenReturn(item);
         ResponseObject res = foodItemService.deleteFoodItem(1L);
         assertEquals(200, res.getStatusCode());
         assertEquals("Food item deleted successfully", res.getMessage());
     }

     @Test
     void testActivateFoodItem_NotFound() {
         when(foodItemRepository.findById(1L)).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> foodItemService.activateFoodItem(1L));
     }

     @Test
     void testActivateFoodItem_AlreadyActive() {
         FoodItem item = new FoodItem();
         item.setStatus(true);
         when(foodItemRepository.findById(1L)).thenReturn(Optional.of(item));
         ResponseObject res = foodItemService.activateFoodItem(1L);
         assertEquals(400, res.getStatusCode());
         assertEquals("Food item is already active", res.getMessage());
     }

     @Test
     void testActivateFoodItem_NameConflict() {
         FoodItem item = new FoodItem();
         item.setStatus(false);
         item.setName("Fanta");
         when(foodItemRepository.findById(1L)).thenReturn(Optional.of(item));
         when(foodItemRepository.existsByNameIgnoreCaseAndActive("Fanta")).thenReturn(true);
         ResponseObject res = foodItemService.activateFoodItem(1L);
         assertEquals(409, res.getStatusCode());
         assertEquals("Cannot activate: A food item with this name already exists", res.getMessage());
     }

     @Test
     void testActivateFoodItem_Success() {
         FoodItem item = new FoodItem();
         item.setStatus(false);
         item.setName("Fanta");
         when(foodItemRepository.findById(1L)).thenReturn(Optional.of(item));
         when(foodItemRepository.existsByNameIgnoreCaseAndActive("Fanta")).thenReturn(false);
         when(foodItemRepository.save(any())).thenReturn(item);
         ResponseObject res = foodItemService.activateFoodItem(1L);
         assertEquals(200, res.getStatusCode());
         assertEquals("Food item activated successfully", res.getMessage());
     }

     @Test
     void testGetAllFoodItems_Empty() {
         when(foodItemRepository.findAllActive()).thenReturn(Collections.emptyList());
         ResponseObject res = foodItemService.getAllFoodItems();
         assertEquals(200, res.getStatusCode());
         assertTrue(((List<?>)res.getData()).isEmpty());
     }

     @Test
     void testGetAllFoodItems_HasData() {
         FoodItem item = new FoodItem();
         item.setStatus(true);
         when(foodItemRepository.findAllActive()).thenReturn(List.of(item));
         ResponseObject res = foodItemService.getAllFoodItems();
         assertEquals(200, res.getStatusCode());
         assertFalse(((List<?>)res.getData()).isEmpty());
     }

     @Test
     void testGetAllFoodItemsForAdmin_Empty() {
         when(foodItemRepository.findAll()).thenReturn(Collections.emptyList());
         ResponseObject res = foodItemService.getAllFoodItemsForAdmin();
         assertEquals(200, res.getStatusCode());
         assertTrue(((List<?>)res.getData()).isEmpty());
     }

     @Test
     void testGetAllFoodItemsForAdmin_HasData() {
         FoodItem item = new FoodItem();
         when(foodItemRepository.findAll()).thenReturn(List.of(item));
         ResponseObject res = foodItemService.getAllFoodItemsForAdmin();
         assertEquals(200, res.getStatusCode());
         assertFalse(((List<?>)res.getData()).isEmpty());
     }

     @Test
     void testGetFoodItemById_NotFound() {
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> foodItemService.getFoodItemById(1L));
     }

     @Test
     void testGetFoodItemById_Success() {
         FoodItem item = new FoodItem();
         item.setStatus(true);
         when(foodItemRepository.findActiveById(1L)).thenReturn(Optional.of(item));
         ResponseObject res = foodItemService.getFoodItemById(1L);
         assertEquals(200, res.getStatusCode());
         assertEquals("Food item retrieved successfully", res.getMessage());
     }

     @Test
     void testGetFoodItemByIdForAdmin_NotFound() {
         when(foodItemRepository.findById(1L)).thenReturn(Optional.empty());
         assertThrows(ResourceNotFoundException.class, () -> foodItemService.getFoodItemByIdForAdmin(1L));
     }

     @Test
     void testGetFoodItemByIdForAdmin_Success() {
         FoodItem item = new FoodItem();
         when(foodItemRepository.findById(1L)).thenReturn(Optional.of(item));
         ResponseObject res = foodItemService.getFoodItemByIdForAdmin(1L);
         assertEquals(200, res.getStatusCode());
         assertEquals("Food item retrieved successfully for admin", res.getMessage());
     }

     // === Reflection Utils ===
     private boolean invokeShouldUpdateQuantity(FoodItemUpdateRequest request) {
         try {
             var method = FoodItemServiceImpl.class.getDeclaredMethod("shouldUpdateQuantity", FoodItemUpdateRequest.class);
             method.setAccessible(true);
             return (boolean) method.invoke(foodItemService, request);
         } catch (Exception e) {
             throw new RuntimeException(e);
         }
     }

     private boolean invokeShouldSaveInitialHistory(FoodItemRequest request) {
         try {
             var method = FoodItemServiceImpl.class.getDeclaredMethod("shouldSaveInitialHistory", FoodItemRequest.class);
             method.setAccessible(true);
             return (boolean) method.invoke(foodItemService, request);
         } catch (Exception e) {
             throw new RuntimeException(e);
         }
     }
 }
