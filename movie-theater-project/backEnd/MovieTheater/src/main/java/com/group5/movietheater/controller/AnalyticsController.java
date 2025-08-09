package com.group5.movietheater.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.AnalyticsRequest;
import com.group5.movietheater.dto.request.CustomerOrderPatternRequest;
import com.group5.movietheater.dto.request.ProductPerformanceRequest;
import com.group5.movietheater.dto.response.FileDownloadDTO;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.AnalyticsService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AnalyticsController {

    // Constants to avoid duplicate literals
    private static final String API_SECURITY_REQUIREMENT = "api";
    private static final String REPORT_VIEW_AUTHORITY = "hasAnyAuthority('REPORT_VIEW')";
    private static final String CONTENT_DISPOSITION_HEADER = "attachment; filename=";

    private final AnalyticsService analyticsService;

    @PreAuthorize(REPORT_VIEW_AUTHORITY)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PostMapping("/analytics/salesTrends")
    public ResponseEntity<ResponseObject> generateSalesTrendsAnalytics(@RequestBody AnalyticsRequest request) {
        return ResponseEntity.ok(analyticsService.generateAnalytics(request));
    }


    @PreAuthorize(REPORT_VIEW_AUTHORITY)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PostMapping("/analytics/customer-order-patterns")
    public ResponseEntity<ResponseObject> generateCustomerOrderPatternReport(
            @RequestBody CustomerOrderPatternRequest request) {
        return ResponseEntity.ok(analyticsService.generateCustomerOrderPatternReport(request));
    }

    @PreAuthorize(REPORT_VIEW_AUTHORITY)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PostMapping("/analytics/product-performance")
    public ResponseEntity<ResponseObject> generateProductPerformanceReport(
            @RequestBody ProductPerformanceRequest request) {
        return ResponseEntity.ok(analyticsService.generateProductPerformanceReport(request));
    }


}