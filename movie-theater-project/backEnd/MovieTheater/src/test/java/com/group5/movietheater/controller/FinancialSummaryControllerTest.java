package com.group5.movietheater.controller;

import com.group5.movietheater.dto.request.CustomDateRangeFinancialSummaryRequest;
import com.group5.movietheater.dto.request.MonthlyFinancialSummaryRequest;
import com.group5.movietheater.dto.request.QuarterlyFinancialSummaryRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.FinancialSummaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

class FinancialSummaryControllerTest {
    @InjectMocks
    private FinancialSummaryController financialSummaryController;

    @Mock
    private FinancialSummaryService financialSummaryService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGenerateMonthlyFinancialSummary() {
        // Arrange
        MonthlyFinancialSummaryRequest request = new MonthlyFinancialSummaryRequest();
        request.setMonth(1);
        request.setYear(2025);
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Monthly summary", null);
        when(financialSummaryService.generateMonthlyFinancialSummary(any(MonthlyFinancialSummaryRequest.class)))
                .thenReturn(responseObject);

        // Act
        ResponseEntity<ResponseObject> response = financialSummaryController.generateMonthlyFinancialSummary(request);

        // Assert
        assertEquals(responseObject, response.getBody());
        assertEquals(200, response.getStatusCode().value());
        verify(financialSummaryService, times(1)).generateMonthlyFinancialSummary(request);
    }

    @Test
    void testGenerateQuarterlyFinancialSummary() {
        // Arrange
        QuarterlyFinancialSummaryRequest request = new QuarterlyFinancialSummaryRequest();
        request.setQuarter(2);
        request.setYear(2025);
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Quarterly summary", null);
        when(financialSummaryService.generateQuarterlyFinancialSummary(any(QuarterlyFinancialSummaryRequest.class)))
                .thenReturn(responseObject);

        // Act
        ResponseEntity<ResponseObject> response = financialSummaryController.generateQuarterlyFinancialSummary(request);

        // Assert
        assertEquals(responseObject, response.getBody());
        assertEquals(200, response.getStatusCode().value());
        verify(financialSummaryService, times(1)).generateQuarterlyFinancialSummary(request);
    }

    @Test
    void testGenerateCustomDateRangeFinancialSummary() {
        // Arrange
        CustomDateRangeFinancialSummaryRequest request = new CustomDateRangeFinancialSummaryRequest();
        request.setStartDate(LocalDate.parse("2025-01-01"));
        request.setEndDate(LocalDate.parse("2025-01-31"));
        ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "Custom summary", null);
        when(financialSummaryService.generateCustomDateRangeFinancialSummary(any(CustomDateRangeFinancialSummaryRequest.class)))
                .thenReturn(responseObject);

        // Act
        ResponseEntity<ResponseObject> response = financialSummaryController.generateCustomDateRangeFinancialSummary(request);

        // Assert
        assertEquals(responseObject, response.getBody());
        assertEquals(200, response.getStatusCode().value());
        verify(financialSummaryService, times(1)).generateCustomDateRangeFinancialSummary(request);
    }
}
