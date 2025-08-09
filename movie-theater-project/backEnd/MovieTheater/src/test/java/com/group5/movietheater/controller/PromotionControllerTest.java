 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.PromotionRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.enums.DiscountType;
 import com.group5.movietheater.service.PromotionService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.http.ResponseEntity;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.math.BigDecimal;
 import java.time.LocalDateTime;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class PromotionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PromotionService promotionService;

    @InjectMocks
    private PromotionController promotionController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(promotionController).build();
        objectMapper.findAndRegisterModules(); // for LocalDateTime
    }

    @Test
    void testCreatePromotion_Success() throws Exception {
        PromotionRequest request = PromotionRequest.builder()
                .title("Summer Discount")
                .startDate(LocalDateTime.now().plusDays(1))
                .endDate(LocalDateTime.now().plusDays(30))
                .discountType(DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("15.00"))
                .minimumOrderValue(new BigDecimal("100000"))
                .description("Summer discount for all movies")
                .imageUrl("http://example.com/image.jpg")
                .build();

        ResponseObject response = new ResponseObject(HttpStatus.CREATED.value(), "Promotion created successfully.",
 null);

 when(promotionService.createPromotion(any())).thenReturn(ResponseEntity.status(HttpStatus.CREATED).body(response));

        mockMvc.perform(post("/api/promotions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value(201))
                .andExpect(jsonPath("$.message").value("Promotion created successfully."));

        verify(promotionService, times(1)).createPromotion(any());
    }

    @Test
    void testUpdatePromotion_Success() throws Exception {
        Long id = 1L;
        PromotionRequest request = PromotionRequest.builder()
                .title("Updated Promo")
                .startDate(LocalDateTime.now().plusDays(2))
                .endDate(LocalDateTime.now().plusDays(20))
                .discountValue(new BigDecimal("10.00"))
                .discountType(DiscountType.PERCENTAGE)
                .minimumOrderValue(new BigDecimal("50000"))
                .description("Updated promotion")
                .imageUrl("http://example.com/updated.jpg")
                .build();

        ResponseObject response = new ResponseObject(200, "Promotion updated successfully", null);
        when(promotionService.updatePromotion(eq(id), any())).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(put("/api/promotions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Promotion updated successfully"));

        verify(promotionService, times(1)).updatePromotion(eq(id), any());
    }

    @Test
    void testDeletePromotion_Success() throws Exception {
        Long id = 1L;
        ResponseObject response = new ResponseObject(200, "Promotion deleted successfully", null);
        when(promotionService.deletePromotion(id)).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(delete("/api/promotions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Promotion deleted successfully"));

        verify(promotionService, times(1)).deletePromotion(id);
    }

    @Test
    void testGetAllPromotions_Success() throws Exception {
        ResponseObject response = new ResponseObject(200, "Promotions retrieved successfully", null);
        when(promotionService.getAllPromotions(0, 10)).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/promotions/getAll")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Promotions retrieved successfully"));

        verify(promotionService, times(1)).getAllPromotions(0, 10);
    }

    @Test
    void testSearchPromotions_Success() throws Exception {
        String keyword = "discount";
        ResponseObject response = new ResponseObject(200, "Promotions search results", null);
        when(promotionService.searchPromotions(keyword, 0, 10)).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/promotions/search")
                        .param("keyword", keyword)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Promotions search results"));

        verify(promotionService, times(1)).searchPromotions(keyword, 0, 10);
    }

    @Test
    void testSearchPromotions_KeywordTooLong() throws Exception {
        String longKeyword = "ThisIsAVeryLongKeywordThatExceedsTwentyEightCharacters";

        mockMvc.perform(get("/api/promotions/search")
                        .param("keyword", longKeyword)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Keyword must not exceed 28 characters"));

        verify(promotionService, never()).searchPromotions(any(), anyInt(), anyInt());
    }

    @Test
    void testGetPromotionById_Success() throws Exception {
        Long id = 1L;
        ResponseObject response = new ResponseObject(200, "Promotion retrieved successfully", null);
        when(promotionService.getPromotionById(id)).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/promotions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Promotion retrieved successfully"));

        verify(promotionService, times(1)).getPromotionById(id);
    }

    @Test
    void testGetAvailablePromotionById_Success() throws Exception {
        Long id = 1L;
        ResponseObject response = new ResponseObject(200, "Available promotion retrieved successfully", null);
        when(promotionService.getAvailablePromotionById(id)).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/promotions/getAvailableById/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Available promotion retrieved successfully"));

        verify(promotionService, times(1)).getAvailablePromotionById(id);
    }

    @Test
    void testGetUpcomingOrAvailablePromotions_Success() throws Exception {
        ResponseObject response = new ResponseObject(200, "Upcoming or available promotions retrieved successfully",
 null);
        when(promotionService.getUpcomingOrAvailablePromotions()).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/promotions/UpcomingOrAvailable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Upcoming or available promotions retrieved successfully"));

        verify(promotionService, times(1)).getUpcomingOrAvailablePromotions();
    }

    @Test
    void testGetAvailablePromotions_Success() throws Exception {
        ResponseObject response = new ResponseObject(200, "Available promotions retrieved successfully", null);
        when(promotionService.getAvailablePromotions()).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/promotions/Available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Available promotions retrieved successfully"));

        verify(promotionService, times(1)).getAvailablePromotions();
    }

    @Test
    void testGetUnavailablePromotions_Success() throws Exception {
        ResponseObject response = new ResponseObject(200, "Unavailable promotions retrieved successfully", null);
        when(promotionService.getUnavailablePromotions()).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/promotions/Unavailable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Unavailable promotions retrieved successfully"));

        verify(promotionService, times(1)).getUnavailablePromotions();
    }

    @Test
    void testGetPromotionPageCount_Success() throws Exception {
        ResponseObject response = new ResponseObject(200, "Promotion page count retrieved successfully", 5);
        when(promotionService.getPromotionPageCount(10)).thenReturn(response);

        mockMvc.perform(get("/api/promotions/page-count")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Promotion page count retrieved successfully"))
                .andExpect(jsonPath("$.data").value(5));

        verify(promotionService, times(1)).getPromotionPageCount(10);
    }

    @Test
    void testTogglePromotionStatus_Success() throws Exception {
        Long id = 1L;
        ResponseObject response = new ResponseObject(200, "Promotion status toggled successfully", null);
        when(promotionService.togglePromotionStatus(id)).thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(patch("/api/promotions/toggleStatus/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("Promotion status toggled successfully"));

        verify(promotionService, times(1)).togglePromotionStatus(id);
    }
 }
