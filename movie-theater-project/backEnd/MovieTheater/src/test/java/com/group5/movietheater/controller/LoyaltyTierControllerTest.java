 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.request.UpdateTierRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.LoyaltyService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.MediaType;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class LoyaltyTierControllerTest {

    private MockMvc mockMvc;

    @Mock
    private LoyaltyService loyaltyService;

    @InjectMocks
    private LoyaltyTierController loyaltyTierController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(loyaltyTierController).build();
    }

    @Test
    void testGetTiersByLoyaltyProgram_Success() throws Exception {
        // Arrange
        Long loyaltyId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Tiers retrieved successfully",
 null);
        when(loyaltyService.getTiersByLoyaltyId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/LoyaltyTier/{loyaltyId}", loyaltyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Tiers retrieved successfully"));

        verify(loyaltyService, times(1)).getTiersByLoyaltyId(loyaltyId);
    }

    @Test
    void testGetTiersByLoyaltyProgram_NotFound() throws Exception {
        // Arrange
        Long loyaltyId = 999L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Loyalty program not found",
 null);
        when(loyaltyService.getTiersByLoyaltyId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/LoyaltyTier/{loyaltyId}", loyaltyId))
                .andExpect(status().isOk()) // Controller doesn't set status code based on response
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value("Loyalty program not found"));

        verify(loyaltyService, times(1)).getTiersByLoyaltyId(loyaltyId);
    }

    @Test
    void testUpdateTierDiscount_Success() throws Exception {
        // Arrange
        Long tierId = 1L;
        UpdateTierRequest request = new UpdateTierRequest();
        // Set necessary fields in request

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Tier discount updated successfully", null);
        when(loyaltyService.updateTierDiscount(anyLong(), any(UpdateTierRequest.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(put("/api/LoyaltyTier/{tierId}", tierId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Tier discount updated successfully"));

        verify(loyaltyService, times(1)).updateTierDiscount(eq(tierId), any(UpdateTierRequest.class));
    }

    @Test
    void testUpdateTierDiscount_NotFound() throws Exception {
        // Arrange
        Long tierId = 999L;
        UpdateTierRequest request = new UpdateTierRequest();
        // Set necessary fields in request

        ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Tier not found", null);
        when(loyaltyService.updateTierDiscount(anyLong(), any(UpdateTierRequest.class))).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(put("/api/LoyaltyTier/{tierId}", tierId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()) // Controller doesn't set status code based on response
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value("Tier not found"));

        verify(loyaltyService, times(1)).updateTierDiscount(eq(tierId), any(UpdateTierRequest.class));
    }

    @Test
    void testGetTierById_Success() throws Exception {
        // Arrange
        Long tierId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Tier retrieved successfully",
 null);
        when(loyaltyService.getTierById(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/LoyaltyTier/tier/{tierId}", tierId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Tier retrieved successfully"));

        verify(loyaltyService, times(1)).getTierById(tierId);
    }

    @Test
    void testGetTierById_NotFound() throws Exception {
        // Arrange
        Long tierId = 999L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Tier not found", null);
        when(loyaltyService.getTierById(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/LoyaltyTier/tier/{tierId}", tierId))
                .andExpect(status().isOk()) // Controller doesn't set status code based on response
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value("Tier not found"));

        verify(loyaltyService, times(1)).getTierById(tierId);
    }
 }
