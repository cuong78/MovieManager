package com.group5.movietheater.controller;

import com.group5.movietheater.dto.request.AnalyticsRequest;
import com.group5.movietheater.dto.request.CustomerOrderPatternRequest;
import com.group5.movietheater.dto.request.ProductPerformanceRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnalyticsControllerTest {

    @Mock
    private AnalyticsService analyticsService;

    @InjectMocks
    private AnalyticsController analyticsController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGenerateSalesTrendsAnalytics() {
        AnalyticsRequest request = new AnalyticsRequest();
        ResponseObject responseObject = new ResponseObject();
        when(analyticsService.generateAnalytics(request)).thenReturn(responseObject);

        ResponseEntity<ResponseObject> response = analyticsController.generateSalesTrendsAnalytics(request);
        assertEquals(responseObject, response.getBody());
        assertEquals(200, response.getStatusCode().value());
        verify(analyticsService, times(1)).generateAnalytics(request);
    }

    @Test
    void testGenerateCustomerOrderPatternReport() {
        CustomerOrderPatternRequest request = new CustomerOrderPatternRequest();
        ResponseObject responseObject = new ResponseObject();
        when(analyticsService.generateCustomerOrderPatternReport(request)).thenReturn(responseObject);

        ResponseEntity<ResponseObject> response = analyticsController.generateCustomerOrderPatternReport(request);
        assertEquals(responseObject, response.getBody());
        assertEquals(200, response.getStatusCode().value());
        verify(analyticsService, times(1)).generateCustomerOrderPatternReport(request);
    }

    @Test
    void testGenerateProductPerformanceReport() {
        ProductPerformanceRequest request = new ProductPerformanceRequest();
        ResponseObject responseObject = new ResponseObject();
        when(analyticsService.generateProductPerformanceReport(request)).thenReturn(responseObject);

        ResponseEntity<ResponseObject> response = analyticsController.generateProductPerformanceReport(request);
        assertEquals(responseObject, response.getBody());
        assertEquals(200, response.getStatusCode().value());
        verify(analyticsService, times(1)).generateProductPerformanceReport(request);
    }
}

