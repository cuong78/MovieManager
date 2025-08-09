package com.group5.movietheater.controller;

import com.group5.movietheater.dto.request.PromotionUsageRequest;
import com.group5.movietheater.dto.request.RevenueRequest;
import com.group5.movietheater.dto.response.PromotionUsageStats;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.DashboardService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.http.ResponseEntity;

class DashboardControllerTest {

    private DashboardService dashboardService;
    private DashboardController dashboardController;

    @BeforeEach
    void setUp() {
        dashboardService = mock(DashboardService.class);
        dashboardController = new DashboardController(dashboardService);
    }

    @Test
    void testGetOrderVolumeOverview() {
        RevenueRequest request = new RevenueRequest();
        ResponseObject expected = new ResponseObject(200, "OK", "sample");

        when(dashboardService.getDashboardStats(request)).thenReturn(expected);

        ResponseEntity<ResponseObject> response = dashboardController.getOrderVolumeOverview(request);

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("OK", response.getBody().getMessage());
        assertEquals("sample", response.getBody().getData());
    }

    @Test
    void testGenerateRevenueReport() {
        RevenueRequest request = new RevenueRequest();
        ResponseObject expected = new ResponseObject(200, "Revenue OK", "revenue-data");

        when(dashboardService.generateRevenueReport(request)).thenReturn(expected);

        ResponseEntity<ResponseObject> response = dashboardController.generateRevenueReport(request);

        assertEquals(200, response.getBody().getStatusCode());
        assertEquals("Revenue OK", response.getBody().getMessage());
        assertEquals("revenue-data", response.getBody().getData());
    }

    @Test
    void testGetPromotionUsageStats() {
        PromotionUsageRequest req = new PromotionUsageRequest();
        req.setStartDate(LocalDate.of(2024, 1, 1));
        req.setEndDate(LocalDate.of(2024, 1, 31));

        LocalDateTime start = req.getStartDate().atStartOfDay();
        LocalDateTime end = req.getEndDate().atTime(LocalTime.MAX);

        PromotionUsageStats stat = PromotionUsageStats.builder()
                .promotionId(1L)
                .promotionName("Promo A")
                .timesUsed(10)
                .totalDiscounted(new BigDecimal("100.00"))
                .totalRevenue(new BigDecimal("900.00"))
                .build();

        when(dashboardService.getPromotionUsageStats(start, end)).thenReturn(List.of(stat));

        ResponseEntity<ResponseObject> response = dashboardController.getPromotionUsageStats(req);
        ResponseObject result = response.getBody();

        assertEquals(200, result.getStatusCode());
        assertEquals("Promotion usage stats fetched", result.getMessage());

        List<PromotionUsageStats> data = (List<PromotionUsageStats>) result.getData();
        assertEquals(1, data.size());
        assertEquals("Promo A", data.get(0).getPromotionName());
    }
}
