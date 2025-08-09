 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.FoodComboItemRequest;
 import com.group5.movietheater.dto.request.FoodComboRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.FoodComboService;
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

 public class FoodComboControllerTest {

     private MockMvc mockMvc;

     @Mock
     private FoodComboService foodComboService;

     @InjectMocks
     private FoodComboController foodComboController;

     private ObjectMapper objectMapper = new ObjectMapper();

     @BeforeEach
     void setUp() {
         MockitoAnnotations.openMocks(this);
         mockMvc = MockMvcBuilders.standaloneSetup(foodComboController).build();
     }

     @Test
     void testCreateCombo_Success() throws Exception {
         // Arrange
         FoodComboRequest request = new FoodComboRequest();
         request.setName("Lunch Combo");
         request.setPrice(new BigDecimal("19.99"));
         request.setLimitedQuantity(true); // nếu true thì phải set quantityAvailable
         request.setQuantityAvailable(50);
         request.setDescription("Includes main dish, side, and drink");

         // Tạo item hợp lệ
         FoodComboItemRequest item = new FoodComboItemRequest();
         item.setFoodItemId(1L); // giá trị bất kỳ hợp lệ
         item.setQuantity(2);    // >= 1

         request.setItems(List.of(item)); // danh sách không được rỗng

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.OK.value(), "Food combo created successfully", null
         );

         when(foodComboService.createCombo(any(FoodComboRequest.class))).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(post("/api/foodCombos")
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food combo created successfully"));

         verify(foodComboService, times(1)).createCombo(any(FoodComboRequest.class));
     }

     @Test
     void testGetAllCombos_Success() throws Exception {
         // Arrange
         List<Object> combos = new ArrayList<>();
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "All food combos retrieved successfully", combos);
         when(foodComboService.getAllCombos()).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/foodCombos/getAll"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("All food combos retrieved successfully"));

         verify(foodComboService, times(1)).getAllCombos();
     }

     @Test
     void testUpdateCombo_Success() throws Exception {
         // Arrange
         Long comboId = 1L;
         FoodComboRequest request = new FoodComboRequest();
         request.setName("Family Combo");
         request.setPrice(new BigDecimal("25.50"));
         request.setLimitedQuantity(true);
         request.setQuantityAvailable(50);
         request.setDescription("Combo with burgers, fries, and drinks");

         // Tạo item hợp lệ
         FoodComboItemRequest item = new FoodComboItemRequest();
         item.setFoodItemId(1L);
         item.setQuantity(2);

         request.setItems(List.of(item)); // Phải có ít nhất 1 item

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.OK.value(), "Food combo updated successfully", null
         );

         when(foodComboService.updateCombo(eq(comboId), any(FoodComboRequest.class)))
                 .thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(put("/api/foodCombos/{id}", comboId)
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food combo updated successfully"));

         verify(foodComboService, times(1)).updateCombo(eq(comboId), any(FoodComboRequest.class));
     }

     @Test
     void testDeleteFoodCombo_Success() throws Exception {
         // Arrange
         Long comboId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Food combo deleted successfully", null);
         when(foodComboService.deleteCombo(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(delete("/api/foodCombos/{id}", comboId))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food combo deleted successfully"));

         verify(foodComboService, times(1)).deleteCombo(comboId);
     }

     @Test
     void testCreateCombo_BadRequest() throws Exception {
         // Arrange: gửi request không hợp lệ (bỏ trống mọi trường)
         FoodComboRequest request = new FoodComboRequest();

         // Act & Assert
         mockMvc.perform(post("/api/foodCombos")
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isBadRequest());

         // Không được gọi service vì lỗi xảy ra trước đó
         verify(foodComboService, times(0)).createCombo(any(FoodComboRequest.class));
     }

     @Test
     void testUpdateCombo_NotFound() throws Exception {
         // Arrange
         Long comboId = 999L;
         FoodComboRequest request = new FoodComboRequest();
         request.setName("Seafood Combo");
         request.setPrice(new BigDecimal("29.99"));
         request.setLimitedQuantity(false);
         request.setQuantityAvailable(null); // vì limitedQuantity = false ⇒ có thể null
         request.setDescription("Delicious seafood combo");

         // Tạo item hợp lệ
         FoodComboItemRequest item = new FoodComboItemRequest();
         item.setFoodItemId(1L);
         item.setQuantity(2);

         request.setItems(List.of(item)); // phải != null & không rỗng

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.NOT_FOUND.value(), "Food combo not found", null
         );

         when(foodComboService.updateCombo(eq(comboId), any(FoodComboRequest.class)))
                 .thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(put("/api/foodCombos/{id}", comboId)
                         .contentType(MediaType.APPLICATION_JSON)
                         .content(objectMapper.writeValueAsString(request)))
                 .andExpect(status().isNotFound())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                 .andExpect(jsonPath("$.message").value("Food combo not found"));

         verify(foodComboService, times(1)).updateCombo(eq(comboId), any(FoodComboRequest.class));
     }

     @Test
     void testDeleteFoodCombo_NotFound() throws Exception {
         // Arrange
         Long comboId = 999L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Food combo not found", null);
         when(foodComboService.deleteCombo(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(delete("/api/foodCombos/{id}", comboId))
                 .andExpect(status().isNotFound())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                 .andExpect(jsonPath("$.message").value("Food combo not found"));

         verify(foodComboService, times(1)).deleteCombo(comboId);
     }

     @Test
     void testGetComboById_Success() throws Exception {
         // Arrange
         Long comboId = 1L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Food combo retrieved successfully", null);
         when(foodComboService.getComboById(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/foodCombos/{id}", comboId))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Food combo retrieved successfully"));

         verify(foodComboService, times(1)).getComboById(comboId);
     }

     @Test
     void testGetComboById_NotFound() throws Exception {
         // Arrange
         Long comboId = 999L;
         ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Food combo not found", null);
         when(foodComboService.getComboById(anyLong())).thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/foodCombos/{id}", comboId))
                 .andExpect(status().isNotFound())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                 .andExpect(jsonPath("$.message").value("Food combo not found"));

         verify(foodComboService, times(1)).getComboById(comboId);
     }
 }
