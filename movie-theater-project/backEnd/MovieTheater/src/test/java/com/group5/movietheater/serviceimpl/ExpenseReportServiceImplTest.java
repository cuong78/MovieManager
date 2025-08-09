package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.ExpenseReportRequest;
import com.group5.movietheater.dto.response.ExpenseReportResponse;

import com.group5.movietheater.dto.response.FileDownloadDTO;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.RevenueReportResponse;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodItemPurchaseHistory;
import com.group5.movietheater.entity.MonthlyBalance;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.repository.FoodItemPurchaseHistoryRepository;
import com.group5.movietheater.repository.MonthlyBalanceRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.service.DashboardService;
import com.group5.movietheater.service.EmployeeScheduleService;
import com.group5.movietheater.serviceimpl.ExpenseReportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ExpenseReportServiceImplTest {

    @Mock private DashboardService dashboardService;
    @Mock private EmployeeScheduleService employeeScheduleService;
    @Mock private MovieRepository movieRepository;
    @Mock private FoodItemPurchaseHistoryRepository foodItemPurchaseHistoryRepository;
    @Mock private MonthlyBalanceRepository monthlyBalanceRepository;

    @Spy
    @InjectMocks
    private ExpenseReportServiceImpl expenseReportService;

    private ExpenseReportRequest monthRequest;
    private ExpenseReportRequest dateRangeRequest;
    private LocalDate startDate;
    private LocalDate endDate;

    @BeforeEach
    void setUp() {
        // Month-based request
        monthRequest = new ExpenseReportRequest();
        monthRequest.setMonth("2023-05");

        // Date range request
        dateRangeRequest = new ExpenseReportRequest();
        startDate = LocalDate.of(2023, 5, 1);
        endDate = LocalDate.of(2023, 5, 31);
        dateRangeRequest.setStartDate(startDate);
        dateRangeRequest.setEndDate(endDate);

        // Khởi tạo request objects
        monthRequest = new ExpenseReportRequest();
        monthRequest.setMonth("2023-05");

        dateRangeRequest = new ExpenseReportRequest();
        dateRangeRequest.setStartDate(LocalDate.of(2023, 5, 1));
        dateRangeRequest.setEndDate(LocalDate.of(2023, 5, 31));

        // Mock CƠ BẢN cho tất cả dependencies
        setupBasicMocks();
    }

    private void setupBasicMocks() {
        // Mock revenue service
        RevenueReportResponse revenueResponse = new RevenueReportResponse();
        revenueResponse.setSummary(Map.of("totalRevenue", BigDecimal.valueOf(5000000)));
        ResponseObject revenueObj = ResponseObject.builder()
                .data(revenueResponse)
                .build();

        when(dashboardService.generateRevenueReportDateRange(any()))
                .thenReturn(revenueObj);

        // Mock salary service
        when(employeeScheduleService.calculateTotalSalaryForMonth(anyInt(), anyInt()))
                .thenReturn(BigDecimal.valueOf(2000000));
//         when(employeeScheduleService.calculateTotalSalaryForDateRange(any(), any()))
        //               .thenReturn(BigDecimal.valueOf(1000000));

        // Mock repositories
        when(movieRepository.findAll()).thenReturn(Collections.emptyList());
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(any(), any()))
                .thenReturn(Collections.emptyList());
        when(monthlyBalanceRepository.findPreviousMonthBalance(anyInt(), anyInt()))
                .thenReturn(Optional.of(new MonthlyBalance(1L,2023, 4, BigDecimal.valueOf(10000000))));
    }

    @Test
    void testGenerateExpenseReport_WithMonthAndAllExpenses() {
        // Arrange
        ExpenseReportRequest request = new ExpenseReportRequest();
        request.setMonth("2025-06");

        // Revenue
        RevenueReportResponse revenue = new RevenueReportResponse();
        revenue.setSummary(Map.of("totalRevenue", new BigDecimal("200000000")));
        when(dashboardService.generateRevenueReportDateRange(any()))
                .thenReturn(ResponseObject.builder().statusCode(200).data(revenue).build());

        // Salary
        when(employeeScheduleService.calculateTotalSalaryForMonth(2025, 6))
                .thenReturn(new BigDecimal("50000000"));

        // Movie expense
        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setPurchasePrice(new BigDecimal("30000000"));
        movie.setPurchaseDate(LocalDate.of(2025, 6, 10));
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        // Food purchase
        FoodItem foodItem = new FoodItem();
        foodItem.setName("Coke");
        FoodItemPurchaseHistory history = new FoodItemPurchaseHistory();
        history.setFoodItem(foodItem);
        history.setPurchasePrice(new BigDecimal("10000"));
        history.setQuantityAdded(100);
        history.setPurchaseDate(LocalDate.of(2025, 6, 12));
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(any(), any()))
                .thenReturn(List.of(history));

        // Previous balance exists
        MonthlyBalance prev = new MonthlyBalance();
        prev.setEndingBalance(new BigDecimal("100000000"));
        when(monthlyBalanceRepository.findPreviousMonthBalance(2025, 6))
                .thenReturn(Optional.of(prev));

        // Act
        ResponseObject response = expenseReportService.generateExpenseReport(request);

        // Assert
        assertEquals(200, response.getStatusCode());
        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();
        assertEquals("June 2025", report.getPeriod());
        assertEquals(new BigDecimal("200000000"), report.getTotalIncome());
        assertEquals(new BigDecimal("50000000"), report.getSalaryExpenses());
        assertEquals(4, report.getExpenses().size()); // Salary + Movie + Food
    }

    @Test
    void testGenerateExpenseReport_WithDateRange_ZeroIncomeAndSalary_NoPreviousBalance() {
        ExpenseReportRequest request = new ExpenseReportRequest();
        request.setStartDate(LocalDate.of(2025, 5, 1));
        request.setEndDate(LocalDate.of(2025, 5, 31));

        // Revenue response missing "totalRevenue"
        RevenueReportResponse revenue = new RevenueReportResponse();
        revenue.setSummary(new HashMap<>()); // empty
        when(dashboardService.generateRevenueReportDateRange(any()))
                .thenReturn(ResponseObject.builder().statusCode(200).data(revenue).build());

        // Salary
        when(employeeScheduleService.calculateTotalSalaryForDateRange(any(), any()))
                .thenReturn(BigDecimal.ZERO);

        when(movieRepository.findAll()).thenReturn(Collections.emptyList());
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(any(), any()))
                .thenReturn(Collections.emptyList());

        // No previous balance
        when(monthlyBalanceRepository.findPreviousMonthBalance(anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        ResponseObject response = expenseReportService.generateExpenseReport(request);

        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();
        assertEquals("01/05/2025 - 31/05/2025", report.getPeriod());
        assertEquals(new BigDecimal("1000000000"), report.getStartingBalance());
        assertEquals(BigDecimal.ZERO, report.getSalaryExpenses());
        assertEquals(BigDecimal.ZERO, report.getTotalIncome());
        assertEquals(new BigDecimal("1500000"), report.getTotalExpenses());
        assertEquals(new BigDecimal("998500000"), report.getEndingBalance());
        assertEquals(1, report.getExpenses().size());
    }

    @Test
    void testGenerateExpenseReport_OnlySalary_NoMovieOrFood() {
        ExpenseReportRequest request = new ExpenseReportRequest();
        request.setMonth("2025-01");

        // Revenue
        RevenueReportResponse revenue = new RevenueReportResponse();
        revenue.setSummary(Map.of("totalRevenue", new BigDecimal("100000000")));
        when(dashboardService.generateRevenueReportDateRange(any()))
                .thenReturn(ResponseObject.builder().statusCode(200).data(revenue).build());

        when(employeeScheduleService.calculateTotalSalaryForMonth(anyInt(), anyInt()))
                .thenReturn(new BigDecimal("40000000"));

        when(movieRepository.findAll()).thenReturn(Collections.emptyList());
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(any(), any()))
                .thenReturn(Collections.emptyList());
        when(monthlyBalanceRepository.findPreviousMonthBalance(anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        ResponseObject response = expenseReportService.generateExpenseReport(request);
        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();

        assertEquals(new BigDecimal("100000000"), report.getTotalIncome());
        assertEquals(new BigDecimal("40000000"), report.getSalaryExpenses());
        assertEquals(2, report.getExpenses().size());
        assertEquals("Utilities", report.getExpenses().get(0).getCategory());
    }

    @Test
    void generateReport_monthRequest_success() {
        // Setup
        YearMonth yearMonth = YearMonth.parse("2023-05");
        LocalDate expectedStart = yearMonth.atDay(1);
        LocalDate expectedEnd = yearMonth.atEndOfMonth();

        // Mock revenue data
        RevenueReportResponse revenueResponse = new RevenueReportResponse();
        revenueResponse.setSummary(Map.of("totalRevenue", BigDecimal.valueOf(5000000)));
        ResponseObject revenueObj = ResponseObject.builder()
                .data(revenueResponse)
                .build();

        // Mock dependencies
        when(dashboardService.generateRevenueReportDateRange(any()))
                .thenReturn(revenueObj);
        when(employeeScheduleService.calculateTotalSalaryForMonth(2023, 5))
                .thenReturn(BigDecimal.valueOf(2000000));
        when(movieRepository.findAll())
                .thenReturn(Collections.singletonList(createMovieInRange(expectedStart, expectedEnd)));
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(expectedStart, expectedEnd))
                .thenReturn(Collections.singletonList(createFoodPurchase()));
        when(monthlyBalanceRepository.findPreviousMonthBalance(2023, 5))
                .thenReturn(Optional.of(new MonthlyBalance(1L,2023, 4, BigDecimal.valueOf(10000000))));

        // Execute
        ResponseObject response = expenseReportService.generateExpenseReport(monthRequest);

        // Verify
        assertSuccessResponse(response);
        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();

        assertEquals("May 2023", report.getPeriod());
        assertEquals(BigDecimal.valueOf(10000000), report.getStartingBalance());
        assertEquals(BigDecimal.valueOf(5000000), report.getTotalIncome());
        assertEquals(BigDecimal.valueOf(2000000), report.getSalaryExpenses());
        assertTrue(report.getTotalExpenses().compareTo(BigDecimal.valueOf(3500000)) > 0); // Movie + Food + Utilities
        assertEquals(4, report.getExpenses().size());
    }

    @Test
    void generateReport_dateRangeRequest_success() {
        // Mock revenue data
        RevenueReportResponse revenueResponse = new RevenueReportResponse();
        revenueResponse.setSummary(Map.of("totalRevenue", BigDecimal.valueOf(3000000)));
        ResponseObject revenueObj = ResponseObject.builder().data(revenueResponse).build();

        // Mock dependencies
        when(dashboardService.generateRevenueReportDateRange(any())).thenReturn(revenueObj);
        when(employeeScheduleService.calculateTotalSalaryForDateRange(startDate, endDate))
                .thenReturn(BigDecimal.valueOf(1500000));
        when(movieRepository.findAll()).thenReturn(Collections.emptyList()); // No movies
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(startDate, endDate))
                .thenReturn(Collections.emptyList()); // No food purchases
        when(monthlyBalanceRepository.findPreviousMonthBalance(2023, 5))
                .thenReturn(Optional.empty()); // No previous balance

        // Execute
        ResponseObject response = expenseReportService.generateExpenseReport(dateRangeRequest);

        // Verify
        assertSuccessResponse(response);
        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();

        assertEquals("01/05/2023 - 31/05/2023", report.getPeriod());
        assertEquals(BigDecimal.valueOf(1000000000), report.getStartingBalance()); // Default
        assertEquals(BigDecimal.valueOf(3000000), report.getTotalIncome());
        assertEquals(BigDecimal.valueOf(1500000), report.getSalaryExpenses());
        assertTrue(report.getTotalExpenses().compareTo(BigDecimal.valueOf(1500000)) > 0); // Salary + Utilities
    }

    @Test
    void generateReport_noPreviousBalance_usesDefault() {
        RevenueReportResponse revenueResponse = new RevenueReportResponse();
        revenueResponse.setSummary(Map.of("totalRevenue", BigDecimal.valueOf(3000000)));
        ResponseObject revenueObj = ResponseObject.builder()
                .data(revenueResponse)
                .build();

        when(dashboardService.generateRevenueReportDateRange(any()))
                .thenReturn(revenueObj);

        when(employeeScheduleService.calculateTotalSalaryForMonth(2023, 5))
                .thenReturn(BigDecimal.ZERO);

        when(movieRepository.findAll()).thenReturn(Collections.emptyList());
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(any(), any()))
                .thenReturn(Collections.emptyList());

        when(monthlyBalanceRepository.findPreviousMonthBalance(2023, 5))
                .thenReturn(Optional.empty());

        ResponseObject response = expenseReportService.generateExpenseReport(monthRequest);
        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();

        assertEquals(BigDecimal.valueOf(1000000000), report.getStartingBalance());
    }

    @Test
    void generateReport_zeroSalary_notAdded() {
        // Mock revenue data
        RevenueReportResponse revenueResponse = new RevenueReportResponse();
        revenueResponse.setSummary(Map.of("totalRevenue", BigDecimal.valueOf(3000000)));
        ResponseObject revenueObj = ResponseObject.builder()
                .data(revenueResponse)
                .build();

        // Mock dashboard service
        when(dashboardService.generateRevenueReportDateRange(any()))
                .thenReturn(revenueObj);

        // Mock salary calculation
        when(employeeScheduleService.calculateTotalSalaryForMonth(2023, 5))
                .thenReturn(BigDecimal.ZERO);

        // Mock other dependencies
        when(movieRepository.findAll()).thenReturn(Collections.emptyList());
        when(foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(any(), any()))
                .thenReturn(Collections.emptyList());
        when(monthlyBalanceRepository.findPreviousMonthBalance(anyInt(), anyInt()))
                .thenReturn(Optional.of(new MonthlyBalance(1L,2023, 4, BigDecimal.valueOf(10000000))));

        ResponseObject response = expenseReportService.generateExpenseReport(monthRequest);
        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();

        assertTrue(report.getExpenses().stream()
                .noneMatch(e -> "Salary".equals(e.getCategory())));
    }

    @Test
    void generateReport_movieOutsideRange_excluded() {
        Movie movie = createMovieInRange(LocalDate.of(2023, 4, 30)); // Before range
        when(movieRepository.findAll()).thenReturn(Collections.singletonList(movie));
        // ... other mocks

        ResponseObject response = expenseReportService.generateExpenseReport(monthRequest);
        ExpenseReportResponse report = (ExpenseReportResponse) response.getData();

        assertTrue(report.getExpenses().stream()
                .noneMatch(e -> "Movie".equals(e.getCategory())));
    }



//     @Test
//     void exportToPdf_runtimeException_handled() {
//         doThrow(new RuntimeException("Test error"))
//                 .when(expenseReportService).generateExpenseReport(any());
//
//         ResponseObject response = expenseReportService.exportToPdf(monthRequest);
//
//         assertEquals(500, response.getStatusCode());
//         assertTrue(response.getMessage().contains("Failed to generate PDF"));
//     }




    private Movie createMovieInRange(LocalDate purchaseDate) {
        Movie movie = new Movie();
        movie.setMovieId(1L);
        movie.setTitle("Test Movie");
        movie.setPurchaseDate(purchaseDate);
        movie.setPurchasePrice(BigDecimal.valueOf(1000000)); // 1,000,000 VND
        return movie;
    }

    private Movie createMovieInRange(LocalDate start, LocalDate end) {
        LocalDate purchaseDate = start.plusDays(5);
        return createMovieInRange(purchaseDate);
    }

    private FoodItemPurchaseHistory createFoodPurchase() {
        FoodItem foodItem = new FoodItem();
        foodItem.setFoodItemId(1L);
        foodItem.setName("Popcorn");

        FoodItemPurchaseHistory history = new FoodItemPurchaseHistory();
        history.setId(1L);
        history.setFoodItem(foodItem);
        history.setPurchaseDate(LocalDate.now());
        history.setPurchasePrice(BigDecimal.valueOf(50000)); // 50,000 VND per unit
        history.setQuantityAdded(10);
        return history;
    }

    private MonthlyBalance createPreviousMonthlyBalance() {
        return MonthlyBalance.builder()
                .id(1L)
                .year(2023)
                .month(4)
                .endingBalance(BigDecimal.valueOf(10000000))
                .build();
    }

    private RevenueReportResponse createRevenueResponse() {
        RevenueReportResponse response = new RevenueReportResponse();
        response.setSummary(Map.of("totalRevenue", BigDecimal.valueOf(5000000)));
        return response;
    }

    private void assertSuccessResponse(ResponseObject response) {
        assertEquals(200, response.getStatusCode());
        assertNotNull(response.getData());
        assertInstanceOf(ExpenseReportResponse.class, response.getData());
    }

    private void assertExpenseReportValues(
            ExpenseReportResponse report,
            String expectedPeriod,
            BigDecimal expectedStartBalance,
            BigDecimal expectedIncome,
            BigDecimal expectedExpenses,
            int expectedItemCount
    ) {
        assertEquals(expectedPeriod, report.getPeriod());
        assertEquals(expectedStartBalance, report.getStartingBalance());
        assertEquals(expectedIncome, report.getTotalIncome());
        assertTrue(report.getTotalExpenses().compareTo(expectedExpenses) >= 0);
        assertEquals(expectedItemCount, report.getExpenses().size());

        // Verify running balance calculation
        BigDecimal calculatedBalance = report.getStartingBalance()
                .add(report.getTotalIncome())
                .subtract(report.getTotalExpenses());
        assertEquals(calculatedBalance, report.getEndingBalance());
    }

    private void assertExpenseItemExists(
            List<ExpenseReportResponse.ExpenseItem> expenses,
            String category,
            String descriptionContains
    ) {
        assertTrue(expenses.stream().anyMatch(e ->
                e.getCategory().equals(category) &&
                        e.getDescription().contains(descriptionContains)
        ));
    }


    private ExpenseReportResponse createSampleReport() {
        // Create sample expense item
        ExpenseReportResponse.ExpenseItem expenseItem =
                ExpenseReportResponse.ExpenseItem.builder()
                        .category("Test Category")
                        .date(LocalDate.now().format(DateTimeFormatter.ISO_DATE))
                        .description("Test Expense")
                        .amount(BigDecimal.valueOf(100))
                        .runningBalance(BigDecimal.valueOf(900))
                        .build();

        // Build full report
        return ExpenseReportResponse.builder()
                .period("Test Period")
                .startingBalance(BigDecimal.valueOf(1000))
                .totalIncome(BigDecimal.valueOf(500))
                .salaryExpenses(BigDecimal.valueOf(200))
                .totalExpenses(BigDecimal.valueOf(600))
                .endingBalance(BigDecimal.valueOf(900))
                .expenses(Collections.singletonList(expenseItem))
                .build();
    }


}
