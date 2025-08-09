package com.group5.movietheater.serviceimpl;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import com.group5.movietheater.dto.request.CustomDateRangeFinancialSummaryRequest;
import com.group5.movietheater.dto.request.DashboardRequest;
import com.group5.movietheater.dto.request.ExpenseReportRequest;
import com.group5.movietheater.dto.request.MonthlyFinancialSummaryRequest;
import com.group5.movietheater.dto.request.QuarterlyFinancialSummaryRequest;
import com.group5.movietheater.dto.response.CustomDateRangeFinancialSummaryResponse;
import com.group5.movietheater.dto.response.ExpenseReportResponse;
import com.group5.movietheater.dto.response.MonthlyFinancialSummaryResponse;
import com.group5.movietheater.dto.response.QuarterlyFinancialSummaryResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.RevenueReportResponse;
import com.group5.movietheater.service.DashboardService;
import com.group5.movietheater.service.ExpenseReportService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class FinancialSummaryServiceImplTest {
    @Mock
    private DashboardService dashboardService;
    @Mock
    private ExpenseReportService expenseReportService;
    @InjectMocks
    private FinancialSummaryServiceImpl financialSummaryService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private void mockRevenue(BigDecimal revenue) {
        RevenueReportResponse revenueReport = new RevenueReportResponse();
        Map<String, BigDecimal> summary = new HashMap<>();
        summary.put("totalRevenue", revenue);
        revenueReport.setSummary(summary);
        ResponseObject response = ResponseObject.builder().data(revenueReport).build();
        when(dashboardService.generateRevenueReportDateRange(any(DashboardRequest.class))).thenReturn(response);
    }

    private void mockExpense(BigDecimal expense) {
        ExpenseReportResponse expenseReport = new ExpenseReportResponse();
        expenseReport.setTotalExpenses(expense);
        ResponseObject response = ResponseObject.builder().data(expenseReport).build();
        when(expenseReportService.generateExpenseReport(any(ExpenseReportRequest.class))).thenReturn(response);
    }

    @Test
    void testGenerateMonthlyFinancialSummary_profit() {
        mockRevenue(new BigDecimal("1000"));
        mockExpense(new BigDecimal("500"));
        MonthlyFinancialSummaryRequest request = new MonthlyFinancialSummaryRequest();
        request.setMonth(1);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateMonthlyFinancialSummary(request);
        MonthlyFinancialSummaryResponse data = (MonthlyFinancialSummaryResponse) result.getData();
        assertEquals("profit", data.getStatus());
        assertEquals(new BigDecimal("500"), data.getNetProfit());
    }

    @Test
    void testGenerateMonthlyFinancialSummary_loss() {
        mockRevenue(new BigDecimal("400"));
        mockExpense(new BigDecimal("500"));
        MonthlyFinancialSummaryRequest request = new MonthlyFinancialSummaryRequest();
        request.setMonth(2);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateMonthlyFinancialSummary(request);
        MonthlyFinancialSummaryResponse data = (MonthlyFinancialSummaryResponse) result.getData();
        assertEquals("loss", data.getStatus());
        assertEquals(new BigDecimal("-100"), data.getNetProfit());
    }

    @Test
    void testGenerateQuarterlyFinancialSummary_profit() {
        mockRevenue(new BigDecimal("3000"));
        mockExpense(new BigDecimal("1000"));
        QuarterlyFinancialSummaryRequest request = new QuarterlyFinancialSummaryRequest();
        request.setQuarter(1);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateQuarterlyFinancialSummary(request);
        QuarterlyFinancialSummaryResponse data = (QuarterlyFinancialSummaryResponse) result.getData();
        assertEquals("profit", data.getStatus());
        assertEquals(new BigDecimal("2000"), data.getNetProfit());
    }

    @Test
    void testGenerateQuarterlyFinancialSummary_loss() {
        mockRevenue(new BigDecimal("1000"));
        mockExpense(new BigDecimal("2000"));
        QuarterlyFinancialSummaryRequest request = new QuarterlyFinancialSummaryRequest();
        request.setQuarter(2);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateQuarterlyFinancialSummary(request);
        QuarterlyFinancialSummaryResponse data = (QuarterlyFinancialSummaryResponse) result.getData();
        assertEquals("loss", data.getStatus());
        assertEquals(new BigDecimal("-1000"), data.getNetProfit());
    }

    @Test
    void testGenerateCustomDateRangeFinancialSummary_profit() {
        mockRevenue(new BigDecimal("500"));
        mockExpense(new BigDecimal("100"));
        CustomDateRangeFinancialSummaryRequest request = new CustomDateRangeFinancialSummaryRequest();
        request.setStartDate(LocalDate.of(2024, 1, 1));
        request.setEndDate(LocalDate.of(2024, 1, 3));
        ResponseObject result = financialSummaryService.generateCustomDateRangeFinancialSummary(request);
        CustomDateRangeFinancialSummaryResponse data = (CustomDateRangeFinancialSummaryResponse) result.getData();
        assertEquals("profit", data.getStatus());
        assertEquals(new BigDecimal("400"), data.getNetProfit());
        assertEquals(3, data.getDailyBreakdown().size());
    }

    @Test
    void testGenerateCustomDateRangeFinancialSummary_loss() {
        mockRevenue(new BigDecimal("100"));
        mockExpense(new BigDecimal("200"));
        CustomDateRangeFinancialSummaryRequest request = new CustomDateRangeFinancialSummaryRequest();
        request.setStartDate(LocalDate.of(2024, 2, 1));
        request.setEndDate(LocalDate.of(2024, 2, 2));
        ResponseObject result = financialSummaryService.generateCustomDateRangeFinancialSummary(request);
        CustomDateRangeFinancialSummaryResponse data = (CustomDateRangeFinancialSummaryResponse) result.getData();
        assertEquals("loss", data.getStatus());
        assertEquals(new BigDecimal("-100"), data.getNetProfit());
        assertEquals(2, data.getDailyBreakdown().size());
    }

    @Test
    void testMonthlyComparison_zeroPreviousProfit() {
        mockRevenue(new BigDecimal("1000"));
        mockExpense(new BigDecimal("500"));
        MonthlyFinancialSummaryRequest request = new MonthlyFinancialSummaryRequest();
        request.setMonth(1);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateMonthlyFinancialSummary(request);
        MonthlyFinancialSummaryResponse data = (MonthlyFinancialSummaryResponse) result.getData();
        assertFalse(data.getComparison().getPreviousMonth().getProfitChange().contains("+∞%"));
    }

    @Test
    void testQuarterlyComparison_zeroPreviousProfit() {
        mockRevenue(new BigDecimal("1000"));
        mockExpense(new BigDecimal("500"));
        QuarterlyFinancialSummaryRequest request = new QuarterlyFinancialSummaryRequest();
        request.setQuarter(1);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateQuarterlyFinancialSummary(request);
        QuarterlyFinancialSummaryResponse data = (QuarterlyFinancialSummaryResponse) result.getData();
        assertFalse(data.getComparison().getPreviousQuarter().getProfitChange().contains("+∞%"));
    }

    @Test
    void testGenerateMonthlyFinancialSummary_breakEven() {
        mockRevenue(new BigDecimal("500"));
        mockExpense(new BigDecimal("500"));
        MonthlyFinancialSummaryRequest request = new MonthlyFinancialSummaryRequest();
        request.setMonth(3);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateMonthlyFinancialSummary(request);
        MonthlyFinancialSummaryResponse data = (MonthlyFinancialSummaryResponse) result.getData();
        assertEquals("profit", data.getStatus());
        assertEquals(BigDecimal.ZERO, data.getNetProfit());
    }

    @Test
    void testGenerateQuarterlyFinancialSummary_breakEven() {
        mockRevenue(new BigDecimal("1000"));
        mockExpense(new BigDecimal("1000"));
        QuarterlyFinancialSummaryRequest request = new QuarterlyFinancialSummaryRequest();
        request.setQuarter(3);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateQuarterlyFinancialSummary(request);
        QuarterlyFinancialSummaryResponse data = (QuarterlyFinancialSummaryResponse) result.getData();
        assertEquals("profit", data.getStatus());
        assertEquals(BigDecimal.ZERO, data.getNetProfit());
    }

    @Test
    void testGenerateCustomDateRangeFinancialSummary_singleDay() {
        mockRevenue(new BigDecimal("100"));
        mockExpense(new BigDecimal("50"));
        CustomDateRangeFinancialSummaryRequest request = new CustomDateRangeFinancialSummaryRequest();
        LocalDate date = LocalDate.of(2024, 4, 1);
        request.setStartDate(date);
        request.setEndDate(date);
        ResponseObject result = financialSummaryService.generateCustomDateRangeFinancialSummary(request);
        CustomDateRangeFinancialSummaryResponse data = (CustomDateRangeFinancialSummaryResponse) result.getData();
        assertEquals("profit", data.getStatus());
        assertEquals(new BigDecimal("50"), data.getNetProfit());
        assertEquals(1, data.getDailyBreakdown().size());
    }

    @Test
    void testGenerateCustomDateRangeFinancialSummary_invalidRange() {
        mockRevenue(BigDecimal.ZERO);
        mockExpense(BigDecimal.ZERO);
        CustomDateRangeFinancialSummaryRequest request = new CustomDateRangeFinancialSummaryRequest();
        request.setStartDate(LocalDate.of(2024, 5, 2));
        request.setEndDate(LocalDate.of(2024, 5, 1)); // endDate before startDate
        ResponseObject result = financialSummaryService.generateCustomDateRangeFinancialSummary(request);
        CustomDateRangeFinancialSummaryResponse data = (CustomDateRangeFinancialSummaryResponse) result.getData();
        assertEquals("profit", data.getStatus());
        assertEquals(BigDecimal.ZERO, data.getNetProfit());
        assertEquals(0, data.getDailyBreakdown().size());
    }

    @Test
    void testGenerateMonthlyFinancialSummary_previousMonthBoundary() {
        mockRevenue(new BigDecimal("100"));
        mockExpense(new BigDecimal("50"));
        MonthlyFinancialSummaryRequest request = new MonthlyFinancialSummaryRequest();
        request.setMonth(1); // January, previous month is December of previous year
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateMonthlyFinancialSummary(request);
        MonthlyFinancialSummaryResponse data = (MonthlyFinancialSummaryResponse) result.getData();
        assertNotNull(data.getComparison().getPreviousMonth());
    }

    @Test
    void testGenerateQuarterlyFinancialSummary_previousQuarterBoundary() {
        mockRevenue(new BigDecimal("100"));
        mockExpense(new BigDecimal("50"));
        QuarterlyFinancialSummaryRequest request = new QuarterlyFinancialSummaryRequest();
        request.setQuarter(1); // Q1, previous quarter is Q4 of previous year
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateQuarterlyFinancialSummary(request);
        QuarterlyFinancialSummaryResponse data = (QuarterlyFinancialSummaryResponse) result.getData();
        assertNotNull(data.getComparison().getPreviousQuarter());
    }

    @Test
    void testGenerateMonthlyFinancialSummary_currentMonthBreakdown() {
        mockRevenue(new BigDecimal("1000"));
        mockExpense(new BigDecimal("500"));
        MonthlyFinancialSummaryRequest request = new MonthlyFinancialSummaryRequest();
        LocalDate now = LocalDate.now();
        request.setMonth(now.getMonthValue());
        request.setYear(now.getYear());
        ResponseObject result = financialSummaryService.generateMonthlyFinancialSummary(request);
        MonthlyFinancialSummaryResponse data = (MonthlyFinancialSummaryResponse) result.getData();
        assertTrue(data.getWeeklyBreakdown().size() > 0);
    }

    @Test
    void testGenerateQuarterlyFinancialSummary_monthlyBreakdownCount() {
        mockRevenue(new BigDecimal("900"));
        mockExpense(new BigDecimal("600"));
        QuarterlyFinancialSummaryRequest request = new QuarterlyFinancialSummaryRequest();
        request.setQuarter(2);
        request.setYear(2024);
        ResponseObject result = financialSummaryService.generateQuarterlyFinancialSummary(request);
        QuarterlyFinancialSummaryResponse data = (QuarterlyFinancialSummaryResponse) result.getData();
        assertEquals(3, data.getMonthlyBreakdown().size());
    }

    @Test
    void testGenerateCustomDateRangeFinancialSummary_leapYear() {
        mockRevenue(new BigDecimal("2900"));
        mockExpense(new BigDecimal("2800"));
        CustomDateRangeFinancialSummaryRequest request = new CustomDateRangeFinancialSummaryRequest();
        request.setStartDate(LocalDate.of(2024, 2, 28));
        request.setEndDate(LocalDate.of(2024, 2, 29)); // Leap year
        ResponseObject result = financialSummaryService.generateCustomDateRangeFinancialSummary(request);
        CustomDateRangeFinancialSummaryResponse data = (CustomDateRangeFinancialSummaryResponse) result.getData();
        assertEquals(2, data.getDailyBreakdown().size());
    }
}
