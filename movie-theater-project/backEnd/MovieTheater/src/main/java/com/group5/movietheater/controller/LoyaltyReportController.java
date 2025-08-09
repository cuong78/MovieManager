package com.group5.movietheater.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.LoyaltyReportRequest;
import com.group5.movietheater.service.LoyaltyReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/loyalty")
@RequiredArgsConstructor
@SecurityRequirement(name = "api")
public class LoyaltyReportController {

    private final LoyaltyReportService reportService;

    @PostMapping("/{loyaltyId}/reports")
    @PreAuthorize("hasAuthority('REPORT_VIEW')")
    @Operation(summary = "Generate report for specific loyalty program")
    public ResponseEntity<?> generateLoyaltyReport(
            @PathVariable Long loyaltyId, @RequestBody LoyaltyReportRequest request) {
        return reportService.generateReportResponse(loyaltyId, request);
    }


}
