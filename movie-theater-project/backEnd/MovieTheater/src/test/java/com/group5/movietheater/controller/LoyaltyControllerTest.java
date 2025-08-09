 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.entity.User;
 import com.group5.movietheater.service.LoyaltyService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.core.Authentication;
 import org.springframework.test.web.servlet.MockMvc;
 import org.springframework.test.web.servlet.setup.MockMvcBuilders;

 import java.util.ArrayList;
 import java.util.List;

 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;
 import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

 public class LoyaltyControllerTest {

    private MockMvc mockMvc;

    @Mock
    private LoyaltyService loyaltyService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private LoyaltyController loyaltyController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(loyaltyController).build();
    }

    @Test
    void testGetLoyaltyInfoByUserId_Success() throws Exception {
        // Arrange
        Long userId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Loyalty info retrieved successfully", null);
        when(loyaltyService.getLoyaltyInfoByUserId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/loyalty/user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Loyalty info retrieved successfully"));

        verify(loyaltyService, times(1)).getLoyaltyInfoByUserId(userId);
    }

    @Test
    void testGetLoyaltyInfoByUserId_NotFound() throws Exception {
        // Arrange
        Long userId = 999L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "User loyalty info not found", null);
        when(loyaltyService.getLoyaltyInfoByUserId(anyLong())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/loyalty/user/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value("User loyalty info not found"));

        verify(loyaltyService, times(1)).getLoyaltyInfoByUserId(userId);
    }

    @Test
    void testGetLoyaltyInfoByAuthUser_Success() throws Exception {
        Authentication mockAuth = mock(Authentication.class);

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Loyalty info retrieved successfully", null);
        when(loyaltyService.getLoyaltyInfoByAuthUser(any(Authentication.class))).thenReturn(responseObject);

        mockMvc.perform(get("/api/loyalty/me")
                        .principal(mockAuth)) // <== gán principal vào request
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Loyalty info retrieved successfully"));

        verify(loyaltyService, times(1)).getLoyaltyInfoByAuthUser(mockAuth);
    }

    @Test
    void testGetLoyaltyInfoByAuthUser_NotFound() throws Exception {
        Authentication mockAuth = mock(Authentication.class);

        ResponseObject responseObject = new ResponseObject(HttpStatus.NOT_FOUND.value(), "Loyalty info Not Found",
 null);
        when(loyaltyService.getLoyaltyInfoByAuthUser(any(Authentication.class))).thenReturn(responseObject);

        mockMvc.perform(get("/api/loyalty/me")
                        .principal(mockAuth)) // <== gán principal vào request
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value("Loyalty info Not Found"));

        verify(loyaltyService, times(1)).getLoyaltyInfoByAuthUser(mockAuth);
    }

    @Test
    void testGetAllLoyaltyPrograms_Success() throws Exception {
        // Arrange
        List<Object> programs = new ArrayList<>();
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "All loyalty programs retrieved successfully", programs);
        when(loyaltyService.getAllLoyaltyPrograms(anyInt(), anyInt())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/loyalty/programs")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk());

        verify(loyaltyService, times(1)).getAllLoyaltyPrograms(0, 10);
    }

    @Test
    void testGetAvailableLoyaltyPrograms_Success() throws Exception {
        // Arrange
        List<Object> programs = new ArrayList<>();
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Available loyalty programs retrieved successfully", programs);
        when(loyaltyService.getAvailableLoyaltyPrograms(anyInt(), anyInt())).thenReturn(responseObject);

        // Act & Assert
        mockMvc.perform(get("/api/loyalty/programs/available")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk());

        verify(loyaltyService, times(1)).getAvailableLoyaltyPrograms(0, 10);
    }
     @Test
     void testGetPointHistoryForAuthUser_Success() throws Exception {
         // Arrange
         Authentication mockAuth = mock(Authentication.class);
         int page = 0;
         int size = 10;

         List<Object> mockHistoryList = new ArrayList<>();
         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.OK.value(),
                 "Point history retrieved",
                 mockHistoryList
         );

         when(loyaltyService.getPointHistoryForAuthUser(any(Authentication.class), eq(page), eq(size)))
                 .thenReturn(responseObject);

         // Act & Assert
         mockMvc.perform(get("/api/loyalty/point-history")
                         .param("page", String.valueOf(page))
                         .param("size", String.valueOf(size))
                         .principal(mockAuth))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                 .andExpect(jsonPath("$.message").value("Point history retrieved"));

         verify(loyaltyService, times(1)).getPointHistoryForAuthUser(mockAuth, page, size);
     }
     @Test
     void testGetPointHistoryForAuthUser_NotFound() throws Exception {
         Authentication mockAuth = mock(Authentication.class);
         int page = 0;
         int size = 10;

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.NOT_FOUND.value(),
                 "No point history found",
                 null
         );

         when(loyaltyService.getPointHistoryForAuthUser(any(Authentication.class), eq(page), eq(size)))
                 .thenReturn(responseObject);

         mockMvc.perform(get("/api/loyalty/point-history")
                         .param("page", String.valueOf(page))
                         .param("size", String.valueOf(size))
                         .principal(mockAuth))
                 .andExpect(status().isNotFound())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.NOT_FOUND.value()))
                 .andExpect(jsonPath("$.message").value("No point history found"));

         verify(loyaltyService, times(1)).getPointHistoryForAuthUser(mockAuth, page, size);
     }
     @Test
     void testGetPointHistoryForAuthUser_InternalServerError() throws Exception {
         Authentication mockAuth = mock(Authentication.class);
         int page = 0;
         int size = 10;

         ResponseObject responseObject = new ResponseObject(
                 HttpStatus.INTERNAL_SERVER_ERROR.value(),
                 "Something went wrong",
                 null
         );

         when(loyaltyService.getPointHistoryForAuthUser(any(Authentication.class), eq(page), eq(size)))
                 .thenReturn(responseObject);

         mockMvc.perform(get("/api/loyalty/point-history")
                         .param("page", String.valueOf(page))
                         .param("size", String.valueOf(size))
                         .principal(mockAuth))
                 .andExpect(status().isInternalServerError())
                 .andExpect(jsonPath("$.statusCode").value(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                 .andExpect(jsonPath("$.message").value("Something went wrong"));

         verify(loyaltyService, times(1)).getPointHistoryForAuthUser(mockAuth, page, size);
     }

 }
