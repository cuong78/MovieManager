package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.CouponRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Coupon;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.repository.CouponRepository;
import com.group5.movietheater.serviceimpl.CouponServiceImpl;
import com.group5.movietheater.utils.CouponUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    private Coupon coupon;

    @BeforeEach
    void setUp() {
        coupon = Coupon.builder()
                .id(1L)
                .name("Summer Sale")
                .code("SUMMER10")
                .discountValue(BigDecimal.valueOf(10))
                .expirationDate(LocalDateTime.now().plusDays(5))
                .usageLimit(10)
                .usageCount(2)
                .status(true)
                .build();
    }

    @Test
    void testUpdateCoupon_Success() {
        CouponRequest request = new CouponRequest();
        request.setName("Updated Name");
        request.setDiscountValue(BigDecimal.valueOf(15));

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Coupon updated successfully.", response.getBody().getMessage());
    }

    @Test
    void testGetAllCoupons_Success() {
        when(couponRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(coupon)));

        ResponseEntity<ResponseObject> response = couponService.getAllCoupons(0, 10);

        assertEquals(200, response.getBody().getStatusCode());
        assertNotNull(response.getBody().getData());
    }

    @Test
    void testGetAvailableCoupons_Success() {
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getAvailableCoupons(0, 10);

        assertEquals(200, response.getBody().getStatusCode());
    }

    @Test
    void testGetUnavailableCoupons_Success() {
        coupon.setStatus(false);
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getUnavailableCoupons(0, 10);

        assertEquals(200, response.getBody().getStatusCode());
    }

    @Test
    void testSearchCoupons_WithKeyword() {
        when(couponRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(eq("SUMMER"), eq("SUMMER"),
                any()))
                .thenReturn(new PageImpl<>(List.of(coupon)));

        ResponseEntity<ResponseObject> response = couponService.searchCoupons("SUMMER", 0, 10);

        assertEquals(200, response.getBody().getStatusCode());
    }

    @Test
    void testSearchCoupons_BlankKeyword() {
        when(couponRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(coupon)));

        ResponseEntity<ResponseObject> response = couponService.searchCoupons("", 0, 10);

        assertEquals(200, response.getBody().getStatusCode());
    }

    @Test
    void testUpdateCoupon_NotFound() {
        when(couponRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () ->
                couponService.updateCoupon(99L, new CouponRequest()));
    }
    @Test
    void testCreateCoupon_Success_WithManualCode() {
        CouponRequest request = new CouponRequest();
        request.setName("New Year Sale");
        request.setCode("NY2025");
        request.setDiscountValue(BigDecimal.valueOf(10));
        request.setExpirationDate(LocalDateTime.now().plusDays(10));
        request.setUsageLimit(5);

        when(couponRepository.existsByCode("NY2025")).thenReturn(false);
        when(couponRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseObject> response = couponService.createCoupon(request);

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Coupon created successfully.", response.getBody().getMessage());
    }
    @Test
    void testCreateCoupon_Fail_DuplicateCode() {
        CouponRequest request = new CouponRequest();
        request.setCode("DUPLICATE");
        request.setDiscountValue(BigDecimal.valueOf(10));

        when(couponRepository.existsByCode("DUPLICATE")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> couponService.createCoupon(request));
    }
    @Test
    void testCreateCoupon_Fail_InvalidDiscount() {
        CouponRequest request = new CouponRequest();
        request.setCode("ANY");
        request.setDiscountValue(BigDecimal.ZERO);

        when(couponRepository.existsByCode(anyString())).thenReturn(false);

        assertThrows(BadRequestException.class, () -> couponService.createCoupon(request));
    }
    @Test
    void testCreateCoupon_Fail_ExpiredDate() {
        CouponRequest request = new CouponRequest();
        request.setCode("PAST");
        request.setDiscountValue(BigDecimal.TEN);
        request.setExpirationDate(LocalDateTime.now().minusDays(1));

        when(couponRepository.existsByCode(anyString())).thenReturn(false);

        assertThrows(BadRequestException.class, () -> couponService.createCoupon(request));
    }
    @Test
    void testCreateCoupon_Fail_UsageLimitInvalid() {
        CouponRequest request = new CouponRequest();
        request.setCode("LIMIT");
        request.setDiscountValue(BigDecimal.TEN);
        request.setUsageLimit(0);

        when(couponRepository.existsByCode(anyString())).thenReturn(false);

        assertThrows(BadRequestException.class, () -> couponService.createCoupon(request));
    }
    @Test
    void testToggleCouponStatus_Success() {
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        coupon.setStatus(true);

        ResponseEntity<ResponseObject> response = couponService.toggleCouponStatus(1L);

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Coupon status toggled to false", response.getBody().getMessage());
    }
    @Test
    void testDeleteCoupon_Success() {
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.deleteCoupon(1L);

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Coupon deleted successfully.", response.getBody().getMessage());
        verify(couponRepository).delete(coupon);
    }
    @Test
    void testGetCouponByCode_Fail_Expired() {
        coupon.setExpirationDate(LocalDateTime.now().minusDays(1));
        when(couponRepository.findByCode("EXPIRED")).thenReturn(Optional.of(coupon));

        assertThrows(BadRequestException.class, () -> couponService.getCouponByCode("EXPIRED"));
    }
    @Test
    void testGetCouponByCode_Success() {
        when(couponRepository.findByCode("VALID")).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getCouponByCode("VALID");

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Coupon retrieved successfully", response.getBody().getMessage());
    }
    @Test
    void testGetCouponByCode_Fail_Deactivated() {
        coupon.setStatus(false);
        when(couponRepository.findByCode("INACTIVE")).thenReturn(Optional.of(coupon));

        assertThrows(BadRequestException.class, () -> couponService.getCouponByCode("INACTIVE"));
    }

    @Test
    void testGetCouponByCode_Fail_UsageLimitReached() {
        coupon.setUsageLimit(5);
        coupon.setUsageCount(5);
        when(couponRepository.findByCode("LIMITED")).thenReturn(Optional.of(coupon));

        assertThrows(BadRequestException.class, () -> couponService.getCouponByCode("LIMITED"));
    }

    @Test
    void testGetCouponByCode_Fail_NotFound() {
        when(couponRepository.findByCode("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> couponService.getCouponByCode("UNKNOWN"));
    }
    @Test
    void testCreateCoupon_Success_WithAutoGeneratedCode() {
        CouponRequest request = new CouponRequest();
        request.setName("Auto Code Sale");
        request.setCode(null);  // null triggers auto-generation
        request.setDiscountValue(BigDecimal.TEN);
        request.setExpirationDate(LocalDateTime.now().plusDays(7));
        request.setUsageLimit(10);

        // Mock the static method CouponUtils.generateUniqueCode
        try (MockedStatic<CouponUtils> utilities = mockStatic(CouponUtils.class)) {
            utilities.when(() -> CouponUtils.generateUniqueCode(8)).thenReturn("AUTO1234");

            // Mock existsByCode to avoid infinite loop
            when(couponRepository.existsByCode("AUTO1234")).thenReturn(false);
            when(couponRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            ResponseEntity<ResponseObject> response = couponService.createCoupon(request);

            assertEquals(200, response.getBody().getStatusCode());
            assertEquals("Coupon created successfully.", response.getBody().getMessage());

            Coupon savedCoupon = (Coupon) response.getBody().getData();
            assertEquals("AUTO1234", savedCoupon.getCode());
            assertEquals("Auto Code Sale", savedCoupon.getName());
            assertEquals(BigDecimal.TEN, savedCoupon.getDiscountValue());
        }
    }
    @Test
    void testUpdateCoupon_Fail_DuplicateCode() {
        CouponRequest request = new CouponRequest();
        request.setCode("DUPLICATE");

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.existsByCode("DUPLICATE")).thenReturn(true);

        // Simulate the case where the new code is different from the current one
        coupon.setCode("ORIGINAL");

        assertThrows(BadRequestException.class, () -> couponService.updateCoupon(1L, request));
    }
    @Test
    void testUpdateCoupon_Fail_InvalidDiscountValue() {
        CouponRequest request = new CouponRequest();
        request.setDiscountValue(BigDecimal.ZERO);

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        assertThrows(BadRequestException.class, () -> couponService.updateCoupon(1L, request));
    }
    @Test
    void testUpdateCoupon_Fail_ExpiredDate() {
        CouponRequest request = new CouponRequest();
        request.setExpirationDate(LocalDateTime.now().minusDays(1));

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        assertThrows(BadRequestException.class, () -> couponService.updateCoupon(1L, request));
    }
    @Test
    void testUpdateCoupon_Fail_InvalidUsageLimit() {
        CouponRequest request = new CouponRequest();
        request.setUsageLimit(0);

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        assertThrows(BadRequestException.class, () -> couponService.updateCoupon(1L, request));
    }
    @Test
    void testGetUnavailableCoupons_StatusFalse() {
        coupon.setStatus(false);

        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getUnavailableCoupons(0, 10);

        assertEquals(200, response.getBody().getStatusCode());


        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(1, coupons.size());
    }

    @Test
    void testGetUnavailableCoupons_Expired() {
        coupon.setExpirationDate(LocalDateTime.now().minusDays(1));
        coupon.setStatus(true); // active
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getUnavailableCoupons(0, 10);

        assertEquals(200, response.getBody().getStatusCode());

        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(1, coupons.size());
    }

    @Test
    void testGetUnavailableCoupons_UsageLimitReached() {
        coupon.setUsageLimit(5);
        coupon.setUsageCount(5);
        coupon.setStatus(true);
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getUnavailableCoupons(0, 10);

        assertEquals(200, response.getBody().getStatusCode());


        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(1, coupons.size());
    }

    @Test
    void testGetUnavailableCoupons_MultipleInvalidConditions() {
        coupon.setStatus(false);
        coupon.setExpirationDate(LocalDateTime.now().minusDays(1));
        coupon.setUsageLimit(3);
        coupon.setUsageCount(3);

        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getUnavailableCoupons(0, 10);

        assertEquals(200, response.getBody().getStatusCode());

        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(1, coupons.size());
    }

    @Test
    void testUpdateCoupon_SetNewExpirationDate() {
        CouponRequest request = new CouponRequest();
        LocalDateTime futureDate = LocalDateTime.now().plusDays(5);
        request.setExpirationDate(futureDate);

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        Coupon updatedCoupon = (Coupon) response.getBody().getData();
        assertEquals(futureDate, updatedCoupon.getExpirationDate());
    }
    @Test
    void testUpdateCoupon_SetUsageLimit() {
        CouponRequest request = new CouponRequest();
        request.setUsageLimit(20);

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        Coupon updatedCoupon = (Coupon) response.getBody().getData();
        assertEquals(20, updatedCoupon.getUsageLimit());
    }
    @Test
    void testUpdateCoupon_Success_UpdateCode() {
        CouponRequest request = new CouponRequest();
        request.setCode("NEWCODE2025"); // different from "SUMMER10"

        coupon.setCode("OLDCODE"); // existing code in DB

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.existsByCode("NEWCODE2025")).thenReturn(false);

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        Coupon updatedCoupon = (Coupon) response.getBody().getData();
        assertEquals("NEWCODE2025", updatedCoupon.getCode());
    }

    @Test
    void testGetCouponById_Success() {
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getCouponById(1L);

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Coupon retrieved successfully", response.getBody().getMessage());
        assertEquals(coupon, response.getBody().getData());
    }
    @Test
    void testCreateCoupon_Success_WithNullCode() {
        CouponRequest request = new CouponRequest();
        request.setName("Auto Code Test");
        request.setCode(null);
        request.setDiscountValue(BigDecimal.TEN);
        request.setExpirationDate(LocalDateTime.now().plusDays(5));
        request.setUsageLimit(5);

        try (MockedStatic<CouponUtils> mockedStatic = mockStatic(CouponUtils.class)) {
            mockedStatic.when(() -> CouponUtils.generateUniqueCode(8)).thenReturn("AUTO9999");
            when(couponRepository.existsByCode("AUTO9999")).thenReturn(false);
            when(couponRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ResponseEntity<ResponseObject> response = couponService.createCoupon(request);

            assertEquals(200, response.getBody().getStatusCode());
            Coupon savedCoupon = (Coupon) response.getBody().getData();
            assertEquals("AUTO9999", savedCoupon.getCode());
        }
    }
    @Test
    void testCreateCoupon_BlankCode_ShouldAutoGenerate() {
        CouponRequest request = new CouponRequest();
        request.setName("Blank Code");
        request.setCode("   ");
        request.setDiscountValue(BigDecimal.valueOf(5));
        request.setExpirationDate(LocalDateTime.now().plusDays(5));
        request.setUsageLimit(2);

        try (MockedStatic<CouponUtils> mockedStatic = mockStatic(CouponUtils.class)) {
            mockedStatic.when(() -> CouponUtils.generateUniqueCode(8)).thenReturn("BLANK001");
            when(couponRepository.existsByCode("BLANK001")).thenReturn(false);
            when(couponRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            ResponseEntity<ResponseObject> response = couponService.createCoupon(request);

            assertEquals(200, response.getBody().getStatusCode());
            Coupon savedCoupon = (Coupon) response.getBody().getData();
            assertEquals("BLANK001", savedCoupon.getCode());
        }
    }
    @Test
    void testCreateCoupon_DiscountNull_ShouldFail() {
        CouponRequest request = new CouponRequest();
        request.setCode("NULLDISC");
        request.setDiscountValue(null);

        when(couponRepository.existsByCode("NULLDISC")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> couponService.createCoupon(request));
    }
    @Test
    void testCreateCoupon_UsageLimitZero_ShouldFail() {
        CouponRequest request = new CouponRequest();
        request.setCode("ZERO");
        request.setDiscountValue(BigDecimal.TEN);
        request.setUsageLimit(0);

        when(couponRepository.existsByCode("ZERO")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> couponService.createCoupon(request));
    }
    @Test
    void testCreateCoupon_Success_NoExpirationOrUsageLimit() {
        CouponRequest request = new CouponRequest();
        request.setName("Open Ended");
        request.setCode("OPEN2025");
        request.setDiscountValue(BigDecimal.valueOf(25));

        when(couponRepository.existsByCode("OPEN2025")).thenReturn(false);
        when(couponRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<ResponseObject> response = couponService.createCoupon(request);

        assertEquals(200, response.getBody().getStatusCode());
        Coupon created = (Coupon) response.getBody().getData();
        assertNull(created.getExpirationDate());
        assertNull(created.getUsageLimit());
    }
    @Test
    void testToggleCouponStatus_ToggleFromTrueToFalse() {
        coupon.setStatus(true);
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<ResponseObject> response = couponService.toggleCouponStatus(1L);

        assertEquals(200, response.getBody().getStatusCode());
        assertFalse(((Coupon) response.getBody().getData()).isStatus());
        assertEquals("Coupon status toggled to false", response.getBody().getMessage());
    }
    @Test
    void testToggleCouponStatus_ToggleFromFalseToTrue() {
        coupon.setStatus(false);
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<ResponseObject> response = couponService.toggleCouponStatus(1L);

        assertEquals(200, response.getBody().getStatusCode());
        assertTrue(((Coupon) response.getBody().getData()).isStatus());
        assertEquals("Coupon status toggled to true", response.getBody().getMessage());
    }
    @Test
    void testToggleCouponStatus_CouponNotFound_ShouldThrow() {
        when(couponRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> couponService.toggleCouponStatus(999L));
    }
    @Test
    void testCreateCoupon_AutoCode_FirstCodeUnique() {
        CouponRequest request = new CouponRequest();
        request.setName("Auto Coupon");
        request.setCode(null);
        request.setDiscountValue(BigDecimal.TEN);
        request.setExpirationDate(LocalDateTime.now().plusDays(7));
        request.setUsageLimit(5);

        try (MockedStatic<CouponUtils> utilsMock = mockStatic(CouponUtils.class)) {
            utilsMock.when(() -> CouponUtils.generateUniqueCode(8)).thenReturn("UNIQUE123");

            when(couponRepository.existsByCode("UNIQUE123")).thenReturn(false);
            when(couponRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ResponseEntity<ResponseObject> response = couponService.createCoupon(request);

            assertEquals(200, response.getBody().getStatusCode());
            Coupon savedCoupon = (Coupon) response.getBody().getData();
            assertEquals("UNIQUE123", savedCoupon.getCode());
        }
    }
    @Test
    void testCreateCoupon_AutoCode_FirstCodeExistsThenUnique() {
        CouponRequest request = new CouponRequest();
        request.setName("Retry Coupon");
        request.setCode(null);  // triggers auto-generation
        request.setDiscountValue(BigDecimal.TEN);
        request.setExpirationDate(LocalDateTime.now().plusDays(7));
        request.setUsageLimit(10);

        try (MockedStatic<CouponUtils> utilsMock = mockStatic(CouponUtils.class)) {
            utilsMock.when(() -> CouponUtils.generateUniqueCode(8))
                    .thenReturn("DUPLICATE", "UNIQUE456");

            when(couponRepository.existsByCode("DUPLICATE")).thenReturn(true);
            when(couponRepository.existsByCode("UNIQUE456")).thenReturn(false);
            when(couponRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ResponseEntity<ResponseObject> response = couponService.createCoupon(request);

            assertEquals(200, response.getBody().getStatusCode());
            Coupon savedCoupon = (Coupon) response.getBody().getData();
            assertEquals("UNIQUE456", savedCoupon.getCode());
        }
    }
    @Test
    void testUpdateCoupon_SameCode_NoConflict() {
        CouponRequest request = new CouponRequest();
        request.setCode("SUMMER10"); // same as existing

        coupon.setCode("SUMMER10");
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        assertEquals(200, response.getBody().getStatusCode());
        Coupon updated = (Coupon) response.getBody().getData();
        assertEquals("SUMMER10", updated.getCode());
    }
    @Test
    void testUpdateCoupon_NewCodeConflict_ThrowsException() {
        CouponRequest request = new CouponRequest();
        request.setCode("DUPLICATE");

        coupon.setCode("ORIGINAL"); // old code

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.existsByCode("DUPLICATE")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> couponService.updateCoupon(1L, request));
    }
    @Test
    void testUpdateCoupon_NewCodeUnique_Success() {
        CouponRequest request = new CouponRequest();
        request.setCode("NEWCODE");

        coupon.setCode("OLDCODE");

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.existsByCode("NEWCODE")).thenReturn(false);

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        assertEquals(200, response.getBody().getStatusCode());
        Coupon updated = (Coupon) response.getBody().getData();
        assertEquals("NEWCODE", updated.getCode());
    }
    @Test
    void testUpdateCoupon_CodeIsNull_NoUpdate() {
        CouponRequest request = new CouponRequest();
        request.setCode(null); // no update

        coupon.setCode("OLDCODE");
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        assertEquals(200, response.getBody().getStatusCode());
        Coupon updated = (Coupon) response.getBody().getData();
        assertEquals("OLDCODE", updated.getCode());
    }

    @Test
    void testUpdateCoupon_CodeIsBlank_NoUpdate() {
        CouponRequest request = new CouponRequest();
        request.setCode("   "); // blank

        coupon.setCode("OLDCODE");
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.updateCoupon(1L, request);

        assertEquals(200, response.getBody().getStatusCode());
        Coupon updated = (Coupon) response.getBody().getData();
        assertEquals("OLDCODE", updated.getCode());
    }
    @Test
    void testDeleteCoupon_NotFound_ThrowsException() {
        Long couponId = 99L;
        when(couponRepository.findById(couponId)).thenReturn(Optional.empty());

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            couponService.deleteCoupon(couponId);
        });

        assertEquals("Coupon not found", exception.getMessage());
    }
    @Test
    void testGetAvailableCoupons_ValidCoupons() {
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getAvailableCoupons(0, 10);

        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals(1, coupons.size());
    }

    @Test
    void testGetAvailableCoupons_FilteredOut_StatusFalse() {
        coupon.setStatus(false);
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getAvailableCoupons(0, 10);

        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(0, coupons.size());
    }


    @Test
    void testGetAvailableCoupons_FilteredOut_Expired() {
        coupon.setExpirationDate(LocalDateTime.now().minusDays(1));
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getAvailableCoupons(0, 10);
        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(0, coupons.size());
    }
    @Test
    void testGetAvailableCoupons_FilteredOut_UsageLimitReached() {
        coupon.setUsageCount(5);
        coupon.setUsageLimit(5);
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        ResponseEntity<ResponseObject> response = couponService.getAvailableCoupons(0, 10);
        Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();
        List<?> coupons = (List<?>) dataMap.get("Coupons");

        assertEquals(0, coupons.size());
    }
    @Test
    void testGetAvailableCoupons_Pagination() {
        List<Coupon> coupons = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            Coupon c = new Coupon();
            c.setStatus(true);
            c.setExpirationDate(LocalDateTime.now().plusDays(5));
            c.setUsageLimit(10);
            c.setUsageCount(0);
            coupons.add(c);
        }

        when(couponRepository.findAll()).thenReturn(coupons);

        ResponseEntity<ResponseObject> responsePage0 = couponService.getAvailableCoupons(0, 10);
        Map<String, Object> dataMap0 = (Map<String, Object>) responsePage0.getBody().getData();
        List<?> page0Coupons = (List<?>) dataMap0.get("Coupons");
        assertEquals(10, page0Coupons.size());

        ResponseEntity<ResponseObject> responsePage1 = couponService.getAvailableCoupons(1, 10);
        Map<String, Object> dataMap1 = (Map<String, Object>) responsePage1.getBody().getData();
        List<?> page1Coupons = (List<?>) dataMap1.get("Coupons");
        assertEquals(5, page1Coupons.size());
    }

    @Test
    void testGetUnavailableCoupons_Pagination() {
        List<Coupon> coupons = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            Coupon c = new Coupon();
            c.setStatus(false);
            coupons.add(c);
        }
        when(couponRepository.findAll()).thenReturn(coupons);

        ResponseEntity<ResponseObject> responsePage0 = couponService.getUnavailableCoupons(0, 10);
        Map<String, Object> dataMap0 = (Map<String, Object>) responsePage0.getBody().getData();
        List<?> page0Coupons = (List<?>) dataMap0.get("Coupons");
        assertEquals(10, page0Coupons.size());

        ResponseEntity<ResponseObject> responsePage1 = couponService.getUnavailableCoupons(1, 10);
        Map<String, Object> dataMap1 = (Map<String, Object>) responsePage1.getBody().getData();
        List<?> page1Coupons = (List<?>) dataMap1.get("Coupons");
        assertEquals(5, page1Coupons.size());
    }

}
