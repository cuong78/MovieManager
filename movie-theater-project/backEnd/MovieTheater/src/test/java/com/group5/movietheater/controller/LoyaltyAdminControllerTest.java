 package com.group5.movietheater.controller;

 import com.group5.movietheater.dto.request.LoyaltyPointsAdjustmentRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.LoyaltyService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.junit.jupiter.api.extension.ExtendWith;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.junit.jupiter.MockitoExtension;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.core.Authentication;

 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;

 @ExtendWith(MockitoExtension.class)
 public class LoyaltyAdminControllerTest {

    @Mock
    private LoyaltyService loyaltyService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private LoyaltyAdminController loyaltyAdminController;

    private LoyaltyPointsAdjustmentRequest adjustmentRequest;

    @BeforeEach
    void setUp() {
        adjustmentRequest = new LoyaltyPointsAdjustmentRequest();
        adjustmentRequest.setPointAmount(100);
        adjustmentRequest.setReason("Test adjustment");
    }

    @Test
    void searchById_ShouldReturnOkResponse() {
        when(loyaltyService.searchCustomerById(anyLong())).thenReturn(any());

        ResponseEntity<?> response = loyaltyAdminController.searchById(1L);

        assertEquals(200, response.getStatusCode().value());
        verify(loyaltyService, times(1)).searchCustomerById(1L);
    }

    @Test
    void searchByEmail_ShouldReturnOkResponse() {
        when(loyaltyService.searchCustomerByEmail(anyString())).thenReturn(any());

        ResponseEntity<?> response = loyaltyAdminController.searchByEmail("test@example.com");

        assertEquals(200, response.getStatusCode().value());
        verify(loyaltyService, times(1)).searchCustomerByEmail("test@example.com");
    }

    @Test
    void searchByPhone_ShouldReturnOkResponse() {
        when(loyaltyService.searchCustomerByPhone(anyString())).thenReturn(any());

        ResponseEntity<?> response = loyaltyAdminController.searchByPhone("1234567890");

        assertEquals(200, response.getStatusCode().value());
        verify(loyaltyService, times(1)).searchCustomerByPhone("1234567890");
    }

    @Test
    void adjustLoyaltyPoints_ShouldReturnOkResponse() {
        // Create a mock response object
        ResponseObject mockResponse = mock(ResponseObject.class);

        // Setup mock with proper matchers - FIXED THE SYNTAX ERROR HERE
        when(loyaltyService.adjustLoyaltyPoints(
                anyLong(),
                any(LoyaltyPointsAdjustmentRequest.class),
                any(Authentication.class)))
                .thenReturn(mockResponse);

        // Act
        ResponseEntity<?> response = loyaltyAdminController.adjustLoyaltyPoints(
                1L, adjustmentRequest, authentication);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(loyaltyService, times(1))
                .adjustLoyaltyPoints(
                        eq(1L),
                        eq(adjustmentRequest),
                        eq(authentication));
    }

    @Test
    void adjustLoyaltyPoints_ShouldHandleNullAuthentication() {
        // Setup
        when(loyaltyService.adjustLoyaltyPoints(anyLong(), any(LoyaltyPointsAdjustmentRequest.class), isNull()))
                .thenReturn(mock(ResponseObject.class));

        // Act
        ResponseEntity<?> response = loyaltyAdminController.adjustLoyaltyPoints(
                1L, adjustmentRequest, null);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(loyaltyService, times(1))
                .adjustLoyaltyPoints(eq(1L), eq(adjustmentRequest), isNull());
    }

    @Test
    void adjustLoyaltyPoints_ShouldHandleNullRequest() {
        // Setup
        when(loyaltyService.adjustLoyaltyPoints(anyLong(), isNull(), any(Authentication.class)))
                .thenReturn(mock(ResponseObject.class));

        // Act
        ResponseEntity<?> response = loyaltyAdminController.adjustLoyaltyPoints(
                1L, null, authentication);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(loyaltyService, times(1))
                .adjustLoyaltyPoints(eq(1L), isNull(), eq(authentication));
    }
 }
