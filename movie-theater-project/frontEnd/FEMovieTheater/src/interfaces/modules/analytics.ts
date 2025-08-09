// Analytics Request Interfaces
export interface DateRange {
    startDate: string; // Format: "YYYY-MM-DD" or "YYYY-MM" depending on filter
    endDate: string;
}

export interface SalesTrendsRequest {
    type: 'movie' | 'food' | 'all';
    filter: 'hour' | 'day' | 'month';
    dateRange: DateRange;
}

export interface CustomerOrderPatternRequest {
    filter: {
        category: 'movie' | 'food' | 'all';
        dateRange: DateRange;
    };
}

export interface ProductPerformanceRequest {
    productName?: string; // Optional product name filter
    dateRange: DateRange;
}

// Analytics Response Interfaces
export interface TimeValuePair {
    time: string; // "hour", "date", or "month" depending on filter
    value: number | string; // Can be Integer for orderVolume or BigDecimal for revenue
}

export interface AnalyticsData {
    orderVolume: TimeValuePair[];
    revenue: TimeValuePair[];
    peakPeriods: string[];
    slowPeriods: string[];
}

export interface AnalyticsTotals {
    orderVolume: number;
    revenue: number;
}

export interface SalesTrendsResponse {
    period: string;
    type: string;
    filter: string;
    data: AnalyticsData;
    totals: AnalyticsTotals;
}

export interface CustomerOrderPatternResponse {
    customerId: string;
    name: string;
    totalOrders: number;
    avgOrderValue: number;
    lastOrderDate: string; // ISO date string
}

export interface ProductPerformance {
    productName: string;
    productType: 'movie' | 'food_item' | 'food_combo';
    unitsSold: number;
    revenue: number;
    returnRate: number; // (Canceled orders ÷ Total orders) × 100%
    score: number;
}

export interface ProductPerformanceResponse {
    period: string;
    products: ProductPerformance[];
    topPerformers: ProductPerformance[];
    bottomPerformers: ProductPerformance[];
}

// Export Response Interface
export interface ExportResponse {
    data: Blob;
    headers: {
        'content-disposition'?: string;
    };
} 