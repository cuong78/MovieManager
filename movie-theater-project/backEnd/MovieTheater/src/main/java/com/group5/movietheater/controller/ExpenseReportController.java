package com.group5.movietheater.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.ExpenseReportRequest;
import com.group5.movietheater.dto.response.FileDownloadDTO;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ExpenseReportService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExpenseReportController {
    private final ExpenseReportService expenseReportService;

    @PreAuthorize("hasAnyAuthority('REPORT_VIEW')")
    @SecurityRequirement(name = "api")
    @PostMapping("/expense-reports")
    public ResponseEntity<ResponseObject> generateExpenseReport(@RequestBody ExpenseReportRequest request) {
        return ResponseEntity.ok(expenseReportService.generateExpenseReport(request));
    }

}
