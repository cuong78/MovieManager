package com.group5.movietheater.controller;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.PromotionUsageRequest;
import com.group5.movietheater.dto.request.RevenueRequest;
import com.group5.movietheater.dto.response.PromotionUsageStats;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.DashboardService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/admin/report")
@EnableMethodSecurity
@RestController
@SecurityRequirement(name = "api")
public class DashboardController {
    private final DashboardService dashboardService;

    @PostMapping("/orderVolumeOverview")
    @PreAuthorize("hasAnyAuthority('REPORT_VIEW')")
    public ResponseEntity<ResponseObject> getOrderVolumeOverview(@RequestBody RevenueRequest request) {
        return ResponseEntity.ok(dashboardService.getDashboardStats(request));
    }

    @PostMapping("/revenue")
    @PreAuthorize("hasAnyAuthority('REPORT_VIEW')")
    public ResponseEntity<ResponseObject> generateRevenueReport(@RequestBody RevenueRequest request) {
        return ResponseEntity.ok(dashboardService.generateRevenueReport(request));
    }

    @GetMapping("/promotion-usage")
    @PreAuthorize("hasAnyAuthority('REPORT_VIEW')")
    @Operation(summary = "Time Format: yyyy-MM-dd")
    public ResponseEntity<ResponseObject> getPromotionUsageStats(@Valid PromotionUsageRequest reqDto) {
        LocalDateTime startDateTime = reqDto.getStartDate().atStartOfDay();
        LocalDateTime endDateTime = reqDto.getEndDate().atTime(LocalTime.MAX);

        List<PromotionUsageStats> stats = dashboardService.getPromotionUsageStats(startDateTime, endDateTime);
        return ResponseEntity.ok(new ResponseObject(200, "Promotion usage stats fetched", stats));
    }
}
