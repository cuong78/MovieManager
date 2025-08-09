// DashboardRequest: dùng cho filter thời gian
export interface DashboardRequest {
    startDate: string; // ISO date string, e.g. '2024-06-01'
    endDate: string;   // ISO date string
}

// DashboardResponse: thống kê tổng quan dashboard
export interface DashboardResponse {
    totalOrders: number;
    ordersByCategory: Record<string, number>;
    statusDistribution: Record<string, number>;
    ordersPerDay: Record<string, number>; // key: ISO date string
}

// RevenueReportResponse: báo cáo doanh thu
export interface RevenueReportResponse {
    summary: Record<string, number>; // key: tên, value: doanh thu (BigDecimal -> number)
    details: Array<Record<string, any>>; // từng bản ghi chi tiết
} 