package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.*;

import org.springframework.stereotype.Service;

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
import com.group5.movietheater.service.FinancialSummaryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FinancialSummaryServiceImpl implements FinancialSummaryService {

    // Constants to avoid duplicate literals and magic numbers
    private static final String PROFIT_STATUS = "profit";
    private static final String LOSS_STATUS = "loss";
    private static final String TOTAL_REVENUE_KEY = "totalRevenue";
    private static final String DATE_PATTERN = "dd/MM/yyyy";
    private static final String QUARTER_PREFIX = "Quarter ";

    private static final int QUARTER_MONTHS = 3;
    private static final int FIRST_QUARTER = 1;
    private static final int LAST_QUARTER = 4;
    private static final int FIRST_MONTH = 1;
    private static final int LAST_MONTH = 12;
    private static final int DAYS_IN_WEEK = 6;
    private static final int QUARTER_MONTH_OFFSET = 2;

    private static final int HTTP_OK = 200;

    private final DashboardService dashboardService;
    private final ExpenseReportService expenseReportService;

    private DashboardRequest createDashboardRequest(LocalDate startDate, LocalDate endDate) {
        DashboardRequest dashboardRequest = new DashboardRequest();
        dashboardRequest.setStartDate(startDate);
        dashboardRequest.setEndDate(endDate);
        return dashboardRequest;
    }

    private ExpenseReportRequest createExpenseRequest(LocalDate startDate, LocalDate endDate) {
        ExpenseReportRequest expenseRequest = new ExpenseReportRequest();
        expenseRequest.setStartDate(startDate);
        expenseRequest.setEndDate(endDate);
        return expenseRequest;
    }

    private int calculateWeeksInMonth(LocalDate startDate, LocalDate endDate, WeekFields weekFields) {
        int weeksInMonth = 0;
        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            int weekOfMonth = date.get(weekFields.weekOfMonth());
            if (weekOfMonth > weeksInMonth) {
                weeksInMonth = weekOfMonth;
            }
            date = date.plusDays(1);
        }
        return weeksInMonth;
    }

    /**
     * Helper method to create financial period data
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private FinancialPeriodData createFinancialPeriodData(LocalDate startDate, LocalDate endDate) {
        // Get revenue
        DashboardRequest dashboardRequest = createDashboardRequest(startDate, endDate);
        ResponseObject revenueResponseObj = dashboardService.generateRevenueReportDateRange(dashboardRequest);
        RevenueReportResponse revenueReport = (RevenueReportResponse) revenueResponseObj.getData();
        BigDecimal revenue = revenueReport.getSummary().getOrDefault(TOTAL_REVENUE_KEY, BigDecimal.ZERO);

        // Get expenses
        ExpenseReportRequest expenseRequest = createExpenseRequest(startDate, endDate);
        ResponseObject expenseResponseObj = expenseReportService.generateExpenseReport(expenseRequest);
        ExpenseReportResponse expenseReport = (ExpenseReportResponse) expenseResponseObj.getData();
        BigDecimal expense = expenseReport.getTotalExpenses();

        return new FinancialPeriodData(revenue, expense);
    }

    /**
     * Helper class to hold financial data for a period
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private static class FinancialPeriodData {
        private final BigDecimal revenue;
        private final BigDecimal expense;
        private final BigDecimal netProfit;

        public FinancialPeriodData(BigDecimal revenue, BigDecimal expense) {
            this.revenue = revenue;
            this.expense = expense;
            this.netProfit = revenue.subtract(expense);
        }

        public BigDecimal getRevenue() { return revenue; }
        public BigDecimal getExpense() { return expense; }
        public BigDecimal getNetProfit() { return netProfit; }
    }

    private BigDecimal getNetProfitForPeriod(LocalDate startDate, LocalDate endDate) {
        FinancialPeriodData data = createFinancialPeriodData(startDate, endDate);
        return data.getNetProfit();
    }

    private String calculateProfitChangePercentage(BigDecimal prevProfit, BigDecimal currentProfit) {
        if (prevProfit.compareTo(BigDecimal.ZERO) == 0) {
            // If previous profit was zero, we can't calculate percentage change
            return currentProfit.compareTo(BigDecimal.ZERO) > 0 ? "+∞%" : "0%";
        }

        BigDecimal change = currentProfit.subtract(prevProfit);
        BigDecimal percentageChange = change.multiply(new BigDecimal("100"))
                .divide(prevProfit.abs(), 0, RoundingMode.HALF_UP);

        return (percentageChange.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "") + percentageChange + "%";
    }

    @Override
    public ResponseObject generateMonthlyFinancialSummary(MonthlyFinancialSummaryRequest request) {
        // Determine date range from request
        YearMonth yearMonth = YearMonth.of(request.getYear(), request.getMonth());
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        String period = Month.of(request.getMonth()).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + request.getYear();

        // Get financial data for the period
        FinancialPeriodData periodData = createFinancialPeriodData(startDate, endDate);

        // Determine status
        String status = periodData.getNetProfit().compareTo(BigDecimal.ZERO) >= 0 ? PROFIT_STATUS : LOSS_STATUS;

        // Generate weekly breakdown
        List<MonthlyFinancialSummaryResponse.WeeklyBreakdownItem> weeklyBreakdown =
                generateMonthlyWeeklyBreakdown(startDate, endDate);

        // Generate comparison data with previous month
        MonthlyFinancialSummaryResponse.ComparisonData comparison = generateMonthlyComparisonData(request);

        // Build response
        MonthlyFinancialSummaryResponse response = MonthlyFinancialSummaryResponse.builder()
                .period(period)
                .totalRevenue(periodData.getRevenue())
                .totalExpense(periodData.getExpense())
                .netProfit(periodData.getNetProfit())
                .status(status)
                .weeklyBreakdown(weeklyBreakdown)
                .comparison(comparison)
                .build();

        return ResponseObject.builder()
                .statusCode(HTTP_OK)
                .message("Monthly financial summary generated successfully")
                .data(response)
                .build();
    }

    private List<MonthlyFinancialSummaryResponse.WeeklyBreakdownItem> generateMonthlyWeeklyBreakdown(
            LocalDate startDate, LocalDate endDate) {
        List<MonthlyFinancialSummaryResponse.WeeklyBreakdownItem> breakdown = new ArrayList<>();

        // Get current date to determine how many weeks have passed in the current month
        LocalDate currentDate = LocalDate.now();

        // If we're looking at a past month, include all weeks
        boolean isCurrentMonth =
                startDate.getMonth() == currentDate.getMonth() && startDate.getYear() == currentDate.getYear();

        // Get the week field for the default locale
        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        // Calculate the number of weeks in the month
        int weeksInMonth = calculateWeeksInMonth(startDate, endDate, weekFields);

        // For current month, only include weeks that have passed
        if (isCurrentMonth) {
            int currentWeekOfMonth = currentDate.get(weekFields.weekOfMonth());
            weeksInMonth = Math.min(weeksInMonth, currentWeekOfMonth);
        }

        // Generate breakdown for each week
        for (int week = 1; week <= weeksInMonth; week++) {
            MonthlyFinancialSummaryResponse.WeeklyBreakdownItem weeklyBreakdown =
                    generateMonthlyWeeklyBreakdownItem(startDate, endDate, week, weekFields);
            breakdown.add(weeklyBreakdown);
        }

        return breakdown;
    }

    private MonthlyFinancialSummaryResponse.WeeklyBreakdownItem generateMonthlyWeeklyBreakdownItem(
            LocalDate startDate, LocalDate endDate, int week, WeekFields weekFields) {

        // Calculate start and end date for this week
        LocalDate weekStart = startDate
                .with(weekFields.weekOfMonth(), week)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        // Ensure weekStart is not before the month start
        if (weekStart.isBefore(startDate)) {
            weekStart = startDate;
        }

        LocalDate weekEnd = weekStart.plusDays(DAYS_IN_WEEK);

        // Ensure weekEnd is not after the month end
        if (weekEnd.isAfter(endDate)) {
            weekEnd = endDate;
        }

        // Get financial data for this week
        FinancialPeriodData weekData = createFinancialPeriodData(weekStart, weekEnd);

        // Return weekly breakdown item
        return MonthlyFinancialSummaryResponse.WeeklyBreakdownItem.builder()
                .week(week)
                .revenue(weekData.getRevenue())
                .expense(weekData.getExpense())
                .netProfit(weekData.getNetProfit())
                .build();
    }

    private MonthlyFinancialSummaryResponse.ComparisonData generateMonthlyComparisonData(
            MonthlyFinancialSummaryRequest request) {
        // Compare with previous month
        int prevMonth = request.getMonth() - 1;
        int prevYear = request.getYear();

        if (prevMonth < FIRST_MONTH) {
            prevMonth = LAST_MONTH;
            prevYear--;
        }

        YearMonth prevYearMonth = YearMonth.of(prevYear, prevMonth);
        LocalDate prevStartDate = prevYearMonth.atDay(1);
        LocalDate prevEndDate = prevYearMonth.atEndOfMonth();

        // Get financial data for previous month
        BigDecimal prevNetProfit = getNetProfitForPeriod(prevStartDate, prevEndDate);

        // Get financial data for current month
        YearMonth currentYearMonth = YearMonth.of(request.getYear(), request.getMonth());
        LocalDate currentStartDate = currentYearMonth.atDay(1);
        LocalDate currentEndDate = currentYearMonth.atEndOfMonth();
        BigDecimal currentNetProfit = getNetProfitForPeriod(currentStartDate, currentEndDate);

        // Calculate profit change percentage
        String profitChange = calculateProfitChangePercentage(prevNetProfit, currentNetProfit);

        MonthlyFinancialSummaryResponse.PreviousPeriod previousMonth =
                MonthlyFinancialSummaryResponse.PreviousPeriod.builder()
                        .month(prevMonth)
                        .year(prevYear)
                        .netProfit(prevNetProfit)
                        .profitChange(profitChange)
                        .build();

        return MonthlyFinancialSummaryResponse.ComparisonData.builder()
                .previousMonth(previousMonth)
                .build();
    }

    @Override
    public ResponseObject generateQuarterlyFinancialSummary(QuarterlyFinancialSummaryRequest request) {
        // Determine date range from request
        int quarter = request.getQuarter();
        int year = request.getYear();
        int startMonth = (quarter - 1) * QUARTER_MONTHS + 1;

        LocalDate startDate = LocalDate.of(year, startMonth, 1);
        LocalDate endDate = LocalDate.of(year, startMonth + QUARTER_MONTH_OFFSET, 1).with(TemporalAdjusters.lastDayOfMonth());
        String period = QUARTER_PREFIX + quarter + " " + year;

        // Get financial data for the period
        FinancialPeriodData periodData = createFinancialPeriodData(startDate, endDate);

        // Determine status
        String status = periodData.getNetProfit().compareTo(BigDecimal.ZERO) >= 0 ? PROFIT_STATUS : LOSS_STATUS;

        // Generate monthly breakdown
        List<QuarterlyFinancialSummaryResponse.MonthlyBreakdownItem> monthlyBreakdown =
                generateQuarterlyMonthlyBreakdown(startDate, endDate);

        // Generate comparison data with previous quarter
        QuarterlyFinancialSummaryResponse.ComparisonData comparison = generateQuarterlyComparisonData(request);

        // Build response
        QuarterlyFinancialSummaryResponse response = QuarterlyFinancialSummaryResponse.builder()
                .period(period)
                .totalRevenue(periodData.getRevenue())
                .totalExpense(periodData.getExpense())
                .netProfit(periodData.getNetProfit())
                .status(status)
                .monthlyBreakdown(monthlyBreakdown)
                .comparison(comparison)
                .build();

        return ResponseObject.builder()
                .statusCode(HTTP_OK)
                .message("Quarterly financial summary generated successfully")
                .data(response)
                .build();
    }

    private List<QuarterlyFinancialSummaryResponse.MonthlyBreakdownItem> generateQuarterlyMonthlyBreakdown(
            LocalDate startDate, LocalDate endDate) {
        List<QuarterlyFinancialSummaryResponse.MonthlyBreakdownItem> breakdown = new ArrayList<>();

        // Generate breakdown for each month in the quarter
        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            YearMonth yearMonth = YearMonth.from(date);
            LocalDate monthStart = yearMonth.atDay(1);
            LocalDate monthEnd = yearMonth.atEndOfMonth();

            // Get financial data for this month using helper method
            FinancialPeriodData monthData = createFinancialPeriodData(monthStart, monthEnd);

            // Add to breakdown using helper method
            QuarterlyFinancialSummaryResponse.MonthlyBreakdownItem monthlyBreakdown =
                    createQuarterlyMonthlyBreakdownItem(date, monthData);

            breakdown.add(monthlyBreakdown);

            // Move to next month
            date = date.plusMonths(1);
            if (date.getYear() > endDate.getYear()
                    || (date.getYear() == endDate.getYear() && date.getMonthValue() > endDate.getMonthValue())) {
                break;
            }
        }

        return breakdown;
    }

    /**
     * Helper method to create quarterly monthly breakdown item
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private QuarterlyFinancialSummaryResponse.MonthlyBreakdownItem createQuarterlyMonthlyBreakdownItem(
            LocalDate date, FinancialPeriodData monthData) {
        return QuarterlyFinancialSummaryResponse.MonthlyBreakdownItem.builder()
                .month(date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                .revenue(monthData.getRevenue())
                .expense(monthData.getExpense())
                .netProfit(monthData.getNetProfit())
                .build();
    }

    private QuarterlyFinancialSummaryResponse.ComparisonData generateQuarterlyComparisonData(
            QuarterlyFinancialSummaryRequest request) {
        // Compare with previous quarter
        int prevQuarter = request.getQuarter() - 1;
        int prevYear = request.getYear();

        // Fix: Use constant instead of literal
        if (prevQuarter < FIRST_QUARTER) {
            prevQuarter = LAST_QUARTER;
            prevYear--;
        }

        int prevStartMonth = (prevQuarter - 1) * QUARTER_MONTHS + 1;
        LocalDate prevStartDate = LocalDate.of(prevYear, prevStartMonth, 1);
        LocalDate prevEndDate = LocalDate.of(prevYear, prevStartMonth + QUARTER_MONTH_OFFSET, 1).with(TemporalAdjusters.lastDayOfMonth());

        // Get financial data for previous quarter
        BigDecimal prevNetProfit = getNetProfitForPeriod(prevStartDate, prevEndDate);

        // Get financial data for current quarter
        int currentStartMonth = (request.getQuarter() - 1) * QUARTER_MONTHS + 1;
        LocalDate currentStartDate = LocalDate.of(request.getYear(), currentStartMonth, 1);
        LocalDate currentEndDate =
                LocalDate.of(request.getYear(), currentStartMonth + QUARTER_MONTH_OFFSET, 1).with(TemporalAdjusters.lastDayOfMonth());
        BigDecimal currentNetProfit = getNetProfitForPeriod(currentStartDate, currentEndDate);

        // Calculate profit change percentage
        String profitChange = calculateProfitChangePercentage(prevNetProfit, currentNetProfit);

        QuarterlyFinancialSummaryResponse.PreviousPeriod previousQuarter =
                QuarterlyFinancialSummaryResponse.PreviousPeriod.builder()
                        .quarter(prevQuarter)
                        .year(prevYear)
                        .netProfit(prevNetProfit)
                        .profitChange(profitChange)
                        .build();

        return QuarterlyFinancialSummaryResponse.ComparisonData.builder()
                .previousQuarter(previousQuarter)
                .build();
    }

    @Override
    public ResponseObject generateCustomDateRangeFinancialSummary(CustomDateRangeFinancialSummaryRequest request) {
        // Determine date range from request
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
        String period = startDate.format(DateTimeFormatter.ofPattern(DATE_PATTERN)) + " - "
                + endDate.format(DateTimeFormatter.ofPattern(DATE_PATTERN));

        // Get financial data for the period
        FinancialPeriodData periodData = createFinancialPeriodData(startDate, endDate);

        // Determine status
        String status = periodData.getNetProfit().compareTo(BigDecimal.ZERO) >= 0 ? PROFIT_STATUS : LOSS_STATUS;

        // Generate daily breakdown
        List<CustomDateRangeFinancialSummaryResponse.DailyBreakdownItem> dailyBreakdown =
                generateDailyBreakdown(startDate, endDate);

        // Build response
        CustomDateRangeFinancialSummaryResponse response = CustomDateRangeFinancialSummaryResponse.builder()
                .period(period)
                .totalRevenue(periodData.getRevenue())
                .totalExpense(periodData.getExpense())
                .netProfit(periodData.getNetProfit())
                .status(status)
                .dailyBreakdown(dailyBreakdown)
                .build();

        return ResponseObject.builder()
                .statusCode(HTTP_OK)
                .message("Custom date range financial summary generated successfully")
                .data(response)
                .build();
    }

    private List<CustomDateRangeFinancialSummaryResponse.DailyBreakdownItem> generateDailyBreakdown(
            LocalDate startDate, LocalDate endDate) {
        List<CustomDateRangeFinancialSummaryResponse.DailyBreakdownItem> breakdown = new ArrayList<>();

        // Generate breakdown for each day in the date range
        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            // Get financial data for this day using helper method
            FinancialPeriodData dayData = createFinancialPeriodData(date, date);

            // Add to breakdown using helper method
            CustomDateRangeFinancialSummaryResponse.DailyBreakdownItem dailyBreakdown =
                    createDailyBreakdownItem(date, dayData);

            breakdown.add(dailyBreakdown);

            // Move to next day
            date = date.plusDays(1);
        }

        return breakdown;
    }

    /**
     * Helper method to create daily breakdown item
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private CustomDateRangeFinancialSummaryResponse.DailyBreakdownItem createDailyBreakdownItem(
            LocalDate date, FinancialPeriodData dayData) {
        return CustomDateRangeFinancialSummaryResponse.DailyBreakdownItem.builder()
                .date(date.format(DateTimeFormatter.ofPattern(DATE_PATTERN)))
                .revenue(dayData.getRevenue())
                .expense(dayData.getExpense())
                .netProfit(dayData.getNetProfit())
                .build();
    }
}