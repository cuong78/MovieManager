// Financial Summary Request Interfaces
export interface MonthlyFinancialSummaryRequest {
    month: number;
    year: number;
}

export interface QuarterlyFinancialSummaryRequest {
    quarter: number;
    year: number;
}

export interface CustomDateRangeFinancialSummaryRequest {
    startDate: string; // Format: "yyyy-MM-dd"
    endDate: string; // Format: "yyyy-MM-dd"
}

// Financial Summary Response Interfaces
export interface WeeklyBreakdownItem {
    week: number;
    revenue: number;
    expense: number;
    netProfit: number;
}

export interface PreviousPeriod {
    month?: number;
    year?: number;
    quarter?: number;
    netProfit: number;
    profitChange: string; // e.g., "+20%", "-15%"
}

export interface ComparisonData {
    previousMonth?: PreviousPeriod;
    previousQuarter?: PreviousPeriod;
}

export interface MonthlyFinancialSummaryResponse {
    period: string;
    totalRevenue: number;
    totalExpense: number;
    netProfit: number;
    status: 'profit' | 'loss';
    weeklyBreakdown: WeeklyBreakdownItem[];
    comparison: ComparisonData;
}

export interface MonthlyBreakdownItem {
    month: string;
    revenue: number;
    expense: number;
    netProfit: number;
}

export interface QuarterlyFinancialSummaryResponse {
    period: string;
    totalRevenue: number;
    totalExpense: number;
    netProfit: number;
    status: 'profit' | 'loss';
    monthlyBreakdown: MonthlyBreakdownItem[];
    comparison: ComparisonData;
}

export interface DailyBreakdownItem {
    date: string;
    revenue: number;
    expense: number;
    netProfit: number;
}

export interface CustomDateRangeFinancialSummaryResponse {
    period: string;
    totalRevenue: number;
    totalExpense: number;
    netProfit: number;
    status: 'profit' | 'loss';
    dailyBreakdown: DailyBreakdownItem[];
} 