 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.FoodItemRequest;
 import com.group5.movietheater.dto.request.FoodItemUpdateRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.FoodItemService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.math.BigDecimal;
 import java.util.ArrayList;
 import java.util.List;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class FoodItemControllerTest {

     private MockMvc mockMvc;

     @Mock
     private FoodItemService foodItemService;

     @InjectMocks
     private FoodItemController foodItemController;

     private ObjectMapper objectMapper = new ObjectMapper();

     @BeforeEach
     void setUp() {
         MockitoAnnotations.openMocks(this);
         mockMvc = MockMvcBuilders.standaloneSetup(foodItemController).build();
     }

     @Test
     void testGetAllFoodItems_Success() throws Exception {
         // Arrange
         List<Object> foodItems = new ArrayList<>();
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "All food items retrieved successfully", foodItems);
         when(foodItemService.getAllFoodItems()).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/foodItems/getAll"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("All food items retrieved successfully"));

         verify(foodItemService, times(1)).getAllFoodItems();
     }

     @Test
     void testUpdateFoodItem_Success() throws Exception {
         // Arrange
         Long itemId = 1L;
         FoodItemUpdateRequest request = new FoodItemUpdateRequest();
         request.setName("Burger");
         request.setPrice(new BigDecimal("5.99"));
         request.setQuantityToAdd(10);

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.OK.value(), "Food item updated successfully", null
         );
         when(foodItemService.updateFoodItem(eq(itemId), any(FoodItemUpdateRequest.class)))
                 .thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(put("/api/foodItems/{id}", itemId)
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food item updated successfully"));

         verify(foodItemService, times(1)).updateFoodItem(eq(itemId), any(FoodItemUpdateRequest.class));
     }

     @Test
     void testCreateFoodItem_Success() throws Exception {
         FoodItemRequest request = new FoodItemRequest();
         request.setName("Sushi");                                  // @NotBlank
         request.setPrice(new BigDecimal("12.50"));                 // @NotNull, @DecimalMin(value = "0.0", inclusive = false)
         request.setQuantityAvailable(20);                          // @NotNull, @Min(0)
         request.setPurchasePrice(new BigDecimal("8.50"));          // @NotNull, @DecimalMin(value = "0.0", inclusive = false)

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.OK.value(), "Food item created successfully", null
         );

         when(foodItemService.createFoodItem(any(FoodItemRequest.class))).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(post("/api/foodItems")
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food item created successfully"));

         verify(foodItemService, times(1)).createFoodItem(any(FoodItemRequest.class));
     }

     @Test
     void testDeleteFoodItem_Success() throws Exception {
         // Arrange
         Long itemId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Food item deleted successfully", null);
         when(foodItemService.deleteFoodItem(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(delete("/api/foodItems/{id}", itemId))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food item deleted successfully"));

         verify(foodItemService, times(1)).deleteFoodItem(itemId);
     }

     @Test
     void testUpdateFoodItem_NotFound() throws Exception {
         // Arrange
         Long itemId = 999L;
         FoodItemUpdateRequest request = new FoodItemUpdateRequest();
         request.setName("Ghost Burger");
         request.setPrice(new BigDecimal("15.00"));
         request.setQuantityToAdd(0);

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.NOT_FOUND.value(), "Food item not found", null
         );

         when(foodItemService.updateFoodItem(eq(itemId), any(FoodItemUpdateRequest.class)))
                 .thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(put("/api/foodItems/{id}", itemId)
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isOk()) // Vì controller luôn trả về 200 với ResponseObject
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                 .andExpect(jsonPath("$.message").value("Food item not found"));

         verify(foodItemService, times(1)).updateFoodItem(eq(itemId), any(FoodItemUpdateRequest.class));
     }

     @Test
     void testCreateFoodItem_BadRequest() throws Exception {
         // Arrange: thiếu các trường bắt buộc => vi phạm validation
         FoodItemRequest request = new FoodItemRequest();

         // Act & Assert
         mockMvc.perform(post("/api/foodItems")
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isBadRequest()); // HTTP 400 vì vi phạm @Valid

         // Service sẽ không được gọi vì fail ở validation
         verify(foodItemService, times(0)).createFoodItem(any(FoodItemRequest.class));
     }

     @Test
     void testDeleteFoodItem_NotFound() throws Exception {
         // Arrange
         Long itemId = 999L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Food item not found", null);
         when(foodItemService.deleteFoodItem(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(delete("/api/foodItems/{id}", itemId))
                 .andExpect(status().isNotFound()) // Controller returns the status code from the response object
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                 .andExpect(jsonPath("$.message").value("Food item not found"));

         verify(foodItemService, times(1)).deleteFoodItem(itemId);
     }

     @Test
     void testGetFoodItemById_Success() throws Exception {
         // Arrange
         Long itemId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Food item retrieved successfully", null);
         when(foodItemService.getFoodItemById(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/foodItems/{id}", itemId))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food item retrieved successfully"));

         verify(foodItemService, times(1)).getFoodItemById(itemId);
     }

     @Test
     void testGetFoodItemById_NotFound() throws Exception {
         // Arrange
         Long itemId = 999L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Food item not found", null);
         when(foodItemService.getFoodItemById(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/foodItems/{id}", itemId))
                 .andExpect(status().isNotFound()) // Controller returns the status code from the response object
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                 .andExpect(jsonPath("$.message").value("Food item not found"));

         verify(foodItemService, times(1)).getFoodItemById(itemId);
     }
 }
