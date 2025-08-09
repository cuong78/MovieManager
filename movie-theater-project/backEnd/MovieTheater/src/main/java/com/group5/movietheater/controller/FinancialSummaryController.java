package com.group5.movietheater.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.group5.movietheater.dto.request.CustomDateRangeFinancialSummaryRequest;
import com.group5.movietheater.dto.request.MonthlyFinancialSummaryRequest;
import com.group5.movietheater.dto.request.QuarterlyFinancialSummaryRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.FinancialSummaryService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FinancialSummaryController {

    private static final String REPORT_VIEW_AUTHORITY = "hasAnyAuthority('REPORT_VIEW')";
    private static final String API_SECURITY_REQUIREMENT = "api";

    private final FinancialSummaryService financialSummaryService;

    @PreAuthorize(REPORT_VIEW_AUTHORITY)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PostMapping("/financial-summary/monthly")
    public ResponseEntity<ResponseObject> generateMonthlyFinancialSummary(
            @RequestBody MonthlyFinancialSummaryRequest request) {
        return ResponseEntity.ok(financialSummaryService.generateMonthlyFinancialSummary(request));
    }




    // Quarterly financial summary endpoints
    @PreAuthorize(REPORT_VIEW_AUTHORITY)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PostMapping("/financial-summary/quarterly")
    public ResponseEntity<ResponseObject> generateQuarterlyFinancialSummary(
            @RequestBody QuarterlyFinancialSummaryRequest request) {
        return ResponseEntity.ok(financialSummaryService.generateQuarterlyFinancialSummary(request));
    }



    // Custom date range financial summary endpoints
    @PreAuthorize(REPORT_VIEW_AUTHORITY)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PostMapping("/financial-summary/custom")
    public ResponseEntity<ResponseObject> generateCustomDateRangeFinancialSummary(
            @RequestBody CustomDateRangeFinancialSummaryRequest request) {
        return ResponseEntity.ok(financialSummaryService.generateCustomDateRangeFinancialSummary(request));
    }




}