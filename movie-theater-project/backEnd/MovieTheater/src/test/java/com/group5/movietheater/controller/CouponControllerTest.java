 package com.group5.movietheater.controller;

 import com.fasterxml.jackson.databind.ObjectMapper;
 import com.fasterxml.jackson.databind.SerializationFeature;
 import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
 import com.group5.movietheater.dto.request.CouponRequest;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.service.CouponService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.beans.factory.annotation.Autowired;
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

 public class CouponControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CouponService couponService;


    @InjectMocks
    private CouponController couponController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(couponController).build();

        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Test
    void testCreateCoupon_Success() throws Exception {
        // Arrange
        CouponRequest request = new CouponRequest();
        request.setName("Black Friday Sale"); // Không được blank
        request.setDiscountValue(new BigDecimal("20.00")); // Trong khoảng cho phép
        request.setCode("BLACKFRI20"); // Tùy chọn
        request.setExpirationDate(LocalDateTime.now().plusDays(30));
        request.setUsageLimit(100);

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Coupon created successfully",
 null);
        when(couponService.createCoupon(any(CouponRequest.class))).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(post("/api/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Coupon created successfully"));

        verify(couponService, times(1)).createCoupon(any(CouponRequest.class));
    }

    @Test
    void testGetAllCoupons_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Coupons retrieved successfully",
 null);
        when(couponService.getAllCoupons(anyInt(), anyInt())).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/coupons")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Coupons retrieved successfully"));

        verify(couponService, times(1)).getAllCoupons(0, 10);
    }

    @Test
    void testGetAvailableCoupons_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Available coupons retrieved successfully", null);
        when(couponService.getAvailableCoupons(anyInt(), anyInt())).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/coupons/getAvailable")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Available coupons retrieved successfully"));

        verify(couponService, times(1)).getAvailableCoupons(0, 10);
    }

    @Test
    void testGetUnavailableCoupons_Success() throws Exception {
        // Arrange
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Unavailable coupons retrieved successfully", null);
        when(couponService.getUnavailableCoupons(anyInt(), anyInt())).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/coupons/getUnavailable")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Unavailable coupons retrieved successfully"));

        verify(couponService, times(1)).getUnavailableCoupons(0, 10);
    }

    @Test
    void testSearchCoupons_Success() throws Exception {
        // Arrange
        String keyword = "DISCOUNT";
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Coupons search results", null);
        when(couponService.searchCoupons(anyString(), anyInt(),
 anyInt())).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/coupons/search")
                .param("keyword", keyword)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Coupons search results"));

        verify(couponService, times(1)).searchCoupons(keyword, 0, 10);
    }

    @Test
    void testToggleStatus_Success() throws Exception {
        // Arrange
        Long couponId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Coupon status toggled successfully", null);
        when(couponService.toggleCouponStatus(anyLong())).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(patch("/api/coupons/{id}", couponId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Coupon status toggled successfully"));

        verify(couponService, times(1)).toggleCouponStatus(couponId);
    }

    @Test
    void testUpdateCoupon_Success() throws Exception {
        // Arrange
        Long couponId = 1L;
        CouponRequest request = new CouponRequest();
        request.setName("Summer Sale"); // @NotBlank
        request.setDiscountValue(new BigDecimal("15.00")); // @NotNull, within range
        request.setCode("SUMMER15"); // optional
        request.setExpirationDate(LocalDateTime.now().plusDays(10));
        request.setUsageLimit(100);

        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Coupon updated successfully",
 null);
        when(couponService.updateCoupon(eq(couponId), any(CouponRequest.class)))
                .thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(put("/api/coupons/{id}", couponId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Coupon updated successfully"));

        verify(couponService, times(1)).updateCoupon(eq(couponId), any(CouponRequest.class));
    }

    @Test
    void testDeleteCoupon_Success() throws Exception {
        // Arrange
        Long couponId = 1L;
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Coupon deleted successfully",
 null);
        when(couponService.deleteCoupon(anyLong())).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(delete("/api/coupons/{id}", couponId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Coupon deleted successfully"));

        verify(couponService, times(1)).deleteCoupon(couponId);
    }

    @Test
    void testGetCouponByCode_Success() throws Exception {
        // Arrange
        String couponCode = "DISCOUNT10";
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Coupon retrieved successfully",
 null);
        when(couponService.getCouponByCode(anyString())).thenReturn(ResponseEntity.ok(responseObject));

        // Act & Assert
        mockMvc.perform(get("/api/coupons/check")
                .param("code", couponCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                .andExpect(jsonPath("$.message").value("Coupon retrieved successfully"));

        verify(couponService, times(1)).getCouponByCode(couponCode);
    }
 }
