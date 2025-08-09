// Expense Report Request Interfaces
export interface ExpenseReportRequest {
    month?: string; // Format: "yyyy-MM" (e.g., "2023-11")
    startDate?: string; // Format: "yyyy-MM-dd"
    endDate?: string; // Format: "yyyy-MM-dd"
}

// Expense Report Response Interfaces
export interface ExpenseItem {
    category: string;
    date: string;
    description: string;
    amount: number;
    runningBalance: number;
}

export interface ExpenseReportResponse {
    period: string;
    startingBalance: number;
    totalIncome: number;
    totalExpenses: number;
    endingBalance: number; // startingBalance + totalIncome - totalExpenses
    expenses: ExpenseItem[];
}
