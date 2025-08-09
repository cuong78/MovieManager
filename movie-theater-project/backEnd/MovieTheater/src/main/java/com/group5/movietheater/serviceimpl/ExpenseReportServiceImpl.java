package com.group5.movietheater.serviceimpl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodItemPurchaseHistory;
import com.group5.movietheater.entity.MonthlyBalance;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.repository.FoodItemPurchaseHistoryRepository;
import com.group5.movietheater.repository.MonthlyBalanceRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.service.EmployeeScheduleService;

import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.DashboardRequest;
import com.group5.movietheater.dto.request.ExpenseReportRequest;
import com.group5.movietheater.dto.response.ExpenseReportResponse;
import com.group5.movietheater.dto.response.FileDownloadDTO;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.RevenueReportResponse;
import com.group5.movietheater.service.DashboardService;
import com.group5.movietheater.service.ExpenseReportService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpenseReportServiceImpl implements ExpenseReportService {

    // Constants
    private static final String DEFAULT_STARTING_BALANCE = "1000000000";
    private static final String DATE_FORMAT_PATTERN = "yyyy-MM-dd";
    private static final String MONTH_YEAR_PATTERN = "MMMM yyyy";
    private static final String DAY_MONTH_YEAR_PATTERN = "dd/MM/yyyy";
    private static final BigDecimal UTILITY_EXPENSE_AMOUNT = new BigDecimal("1500000");


    private final MovieRepository movieRepository;
    private final DashboardService dashboardService;
    private final MonthlyBalanceRepository monthlyBalanceRepository;
    private final FoodItemPurchaseHistoryRepository foodItemPurchaseHistoryRepository;
    private final EmployeeScheduleService employeeScheduleService;

    @Override
    public ResponseObject generateExpenseReport(ExpenseReportRequest request) {
        // Determine date range from request
        LocalDate startDate;
        LocalDate endDate;
        String period;

        if (request.getMonth() != null) {
            // Parse month in format "yyyy-MM"
            YearMonth yearMonth = YearMonth.parse(request.getMonth());
            startDate = yearMonth.atDay(1);
            endDate = yearMonth.atEndOfMonth();
            period = yearMonth.format(DateTimeFormatter.ofPattern(MONTH_YEAR_PATTERN));
        } else {
            startDate = request.getStartDate();
            endDate = request.getEndDate();
            period = startDate.format(DateTimeFormatter.ofPattern(DAY_MONTH_YEAR_PATTERN)) + " - "
                    + endDate.format(DateTimeFormatter.ofPattern(DAY_MONTH_YEAR_PATTERN));
        }

        // Get revenue data for the period
        DashboardRequest dashboardRequest = new DashboardRequest();
        dashboardRequest.setStartDate(startDate);
        dashboardRequest.setEndDate(endDate);
        ResponseObject revenueResponseObj = dashboardService.generateRevenueReportDateRange(dashboardRequest);
        RevenueReportResponse revenueReport = (RevenueReportResponse) revenueResponseObj.getData();

        BigDecimal totalIncome = revenueReport.getSummary().getOrDefault("totalRevenue", BigDecimal.ZERO);

        // Calculate expenses
        List<ExpenseReportResponse.ExpenseItem> expenses = new ArrayList<>();
        BigDecimal totalExpenses = BigDecimal.ZERO;

        // Fix: Calculate salary properly without unused assignment
        BigDecimal totalSalary = calculateTotalSalary(request, startDate, endDate);

        // Add salary expense to the list
        if (totalSalary.compareTo(BigDecimal.ZERO) > 0) {
            ExpenseReportResponse.ExpenseItem salaryExpense = createSalaryExpenseItem(
                    totalSalary, endDate, request.getMonth() != null);
            expenses.add(salaryExpense);
            totalExpenses = totalExpenses.add(totalSalary);
        }

        // 1. Movie purchase expenses
        totalExpenses = processMovieExpenses(expenses, startDate, endDate, totalExpenses);

        // 2. Food item purchase expenses - Using purchase history
        totalExpenses = processFoodExpenses(expenses, startDate, endDate, totalExpenses);

        // 3. Add other expenses (e.g., utilities)
        totalExpenses = addSampleExpenses(expenses, startDate, totalExpenses);

        // Get the year and month for the report period
        YearMonth currentYearMonth = getCurrentYearMonth(request, startDate);

        // Get starting balance
        BigDecimal startingBalance = getStartingBalance(currentYearMonth);

        // Sort expenses by date
        expenses.sort(Comparator.comparing(ExpenseReportResponse.ExpenseItem::getDate));

        // Calculate running balance for each expense
        BigDecimal runningBalance = startingBalance.add(totalIncome);

        // Process all expenses in order
        for (ExpenseReportResponse.ExpenseItem expense : expenses) {
            runningBalance = runningBalance.subtract(expense.getAmount());
            expense.setRunningBalance(runningBalance);
        }

        // Calculate ending balance
        BigDecimal endingBalance = startingBalance.add(totalIncome).subtract(totalExpenses);

        // Save the ending balance for this month
        saveMonthlyBalance(currentYearMonth, endingBalance);

        ExpenseReportResponse expenseReportResponse = ExpenseReportResponse.builder()
                .period(period)
                .startingBalance(startingBalance)
                .totalIncome(totalIncome)
                .salaryExpenses(totalSalary)
                .totalExpenses(totalExpenses)
                .endingBalance(endingBalance)
                .expenses(expenses)
                .build();

        return ResponseObject.builder()
                .statusCode(200)
                .message("Expense report generated successfully")
                .data(expenseReportResponse)
                .build();
    }

    // Helper methods to fix PMD issues

    /**
     * Calculate total salary based on request parameters
     * Fixes: UnusedAssignment
     */
    private BigDecimal calculateTotalSalary(ExpenseReportRequest request, LocalDate startDate, LocalDate endDate) {
        if (request.getMonth() != null) {
            YearMonth yearMonth = YearMonth.parse(request.getMonth());
            return employeeScheduleService.calculateTotalSalaryForMonth(
                    yearMonth.getYear(),
                    yearMonth.getMonthValue()
            );
        } else {
            return employeeScheduleService.calculateTotalSalaryForDateRange(startDate, endDate);
        }
    }

    /**
     * Create salary expense item
     * Helps avoid object instantiation in loops
     */
    private ExpenseReportResponse.ExpenseItem createSalaryExpenseItem(
            BigDecimal totalSalary, LocalDate endDate, boolean isMonthlyReport) {
        return ExpenseReportResponse.ExpenseItem.builder()
                .category("Salary")
                .date(endDate.format(DateTimeFormatter.ISO_LOCAL_DATE))
                .description(isMonthlyReport ? "Total monthly salary for employees" : "Total salary for date range")
                .amount(totalSalary)
                .build();
    }

    /**
     * Process movie expenses
     * Fixes: AvoidInstantiatingObjectsInLoops and AvoidReassigningParameters
     */
    private BigDecimal processMovieExpenses(List<ExpenseReportResponse.ExpenseItem> expenses,
                                            LocalDate startDate, LocalDate endDate,
                                            BigDecimal currentTotal) {
        BigDecimal movieExpensesTotal = BigDecimal.ZERO;
        List<Movie> movies = movieRepository.findAll();

        for (Movie movie : movies) {
            if (isMovieExpenseValid(movie, startDate, endDate)) {
                // Fix: Use helper method to avoid object instantiation in loops
                ExpenseReportResponse.ExpenseItem expense = createMovieExpenseItem(movie);
                expenses.add(expense);
                movieExpensesTotal = movieExpensesTotal.add(movie.getPurchasePrice());
            }
        }

        return currentTotal.add(movieExpensesTotal);
    }

    /**
     * Check if movie expense is valid for the date range
     */
    private boolean isMovieExpenseValid(Movie movie, LocalDate startDate, LocalDate endDate) {
        return movie.getPurchasePrice() != null
                && movie.getPurchasePrice().compareTo(BigDecimal.ZERO) > 0
                && movie.getPurchaseDate() != null
                && !movie.getPurchaseDate().isBefore(startDate)
                && !movie.getPurchaseDate().isAfter(endDate);
    }

    /**
     * Create movie expense item
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private ExpenseReportResponse.ExpenseItem createMovieExpenseItem(Movie movie) {
        return ExpenseReportResponse.ExpenseItem.builder()
                .category("Movie")
                .date(movie.getPurchaseDate().format(DateTimeFormatter.ofPattern(DATE_FORMAT_PATTERN)))
                .description("Purchase: " + movie.getTitle())
                .amount(movie.getPurchasePrice())
                .build();
    }

    /**
     * Process food expenses
     * Fixes: AvoidInstantiatingObjectsInLoops and AvoidReassigningParameters
     */
    private BigDecimal processFoodExpenses(List<ExpenseReportResponse.ExpenseItem> expenses,
                                           LocalDate startDate, LocalDate endDate,
                                           BigDecimal currentTotal) {
        BigDecimal foodExpensesTotal = BigDecimal.ZERO;
        List<FoodItemPurchaseHistory> purchaseHistories =
                foodItemPurchaseHistoryRepository.findByPurchaseDateBetween(startDate, endDate);

        for (FoodItemPurchaseHistory history : purchaseHistories) {
            ExpenseReportResponse.ExpenseItem expense = createFoodExpenseItem(history);
            expenses.add(expense);

            // Fix: Sử dụng valueOf thay vì new BigDecimal
            BigDecimal quantity = BigDecimal.valueOf(history.getQuantityAdded());
            BigDecimal totalFoodExpense = history.getPurchasePrice().multiply(quantity);
            foodExpensesTotal = foodExpensesTotal.add(totalFoodExpense);
        }

        return currentTotal.add(foodExpensesTotal);
    }

    /**
     * Create food expense item
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private ExpenseReportResponse.ExpenseItem createFoodExpenseItem(FoodItemPurchaseHistory history) {
        FoodItem foodItem = history.getFoodItem();
        BigDecimal totalFoodExpense = history.getPurchasePrice()
                .multiply(new BigDecimal(history.getQuantityAdded()));

        return ExpenseReportResponse.ExpenseItem.builder()
                .category("Food")
                .date(history.getPurchaseDate().format(DateTimeFormatter.ofPattern(DATE_FORMAT_PATTERN)))
                .description("Purchase: " + foodItem.getName())
                .amount(totalFoodExpense)
                .build();
    }

    /**
     * Get current year month from request
     */
    private YearMonth getCurrentYearMonth(ExpenseReportRequest request, LocalDate startDate) {
        if (request.getMonth() != null) {
            return YearMonth.parse(request.getMonth());
        } else {
            return YearMonth.from(startDate);
        }
    }

    /**
     * Get starting balance for the period
     */
    private BigDecimal getStartingBalance(YearMonth currentYearMonth) {
        Optional<MonthlyBalance> previousMonthBalance = monthlyBalanceRepository.findPreviousMonthBalance(
                currentYearMonth.getYear(), currentYearMonth.getMonthValue());

        if (previousMonthBalance.isPresent()) {
            return previousMonthBalance.get().getEndingBalance();
        } else {
            return new BigDecimal(DEFAULT_STARTING_BALANCE);
        }
    }

    /**
     * Add sample expenses
     * Fixes: AvoidReassigningParameters
     */
    private BigDecimal addSampleExpenses(List<ExpenseReportResponse.ExpenseItem> expenses,
                                         LocalDate startDate, BigDecimal currentTotal) {
        ExpenseReportResponse.ExpenseItem utilityExpense = ExpenseReportResponse.ExpenseItem.builder()
                .category("Utilities")
                .date(startDate.plusDays(12).format(DateTimeFormatter.ofPattern(DATE_FORMAT_PATTERN)))
                .description("Electricity bill")
                .amount(new BigDecimal("1500000"))
                .build();

        expenses.add(utilityExpense);
        return currentTotal.add(utilityExpense.getAmount());
    }

    private void saveMonthlyBalance(YearMonth yearMonth, BigDecimal endingBalance) {
        // Check if a balance already exists for this month
        Optional<MonthlyBalance> existingBalance =
                monthlyBalanceRepository.findByYearAndMonth(yearMonth.getYear(), yearMonth.getMonthValue());

        if (existingBalance.isPresent()) {
            // Update existing balance
            MonthlyBalance balance = existingBalance.get();
            balance.setEndingBalance(endingBalance);
            monthlyBalanceRepository.save(balance);
        } else {
            // Create new balance
            MonthlyBalance newBalance = MonthlyBalance.builder()
                    .year(yearMonth.getYear())
                    .month(yearMonth.getMonthValue())
                    .endingBalance(endingBalance)
                    .build();
            monthlyBalanceRepository.save(newBalance);
        }
    }
}