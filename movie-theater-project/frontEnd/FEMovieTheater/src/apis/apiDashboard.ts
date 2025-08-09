import axiosInstance from "../utils/modules/axiosInstance.ts";


export const apiGetDashboardStats = (data: any) =>
  axiosInstance.post('/api/admin/dashboard/stats', data).then(res => res.data);

export const apiGetDashboardRevenue = (data: any) =>
  axiosInstance.post('/api/admin/report/revenue', data).then(res => res.data);

// AnalyticsRequest: { type: 'movie' | 'food' | 'all', filter: 'hour' | 'day' | 'month', dateRange: { startDate, endDate } }
export const apiGetSalesTrends = (data: any) =>
  axiosInstance.post('/api/analytics/salesTrends', data).then(res => res.data.data);

// CustomerOrderPatternRequest: { filter: { category: 'movie' | 'food', dateRange: { startDate, endDate } } }
export const apiGetCustomerOrderPatterns = (data: any) =>
  axiosInstance.post('/api/analytics/customer-order-patterns', data).then(res => res.data.data);

// ProductPerformanceRequest: { productName?: string, dateRange: { startDate, endDate } }
export const apiGetProductPerformance = (data: any) =>
  axiosInstance.post('/api/analytics/product-performance', data).then(res => res.data.data);

// Loyalty Report
export const apiGetLoyaltyReport = (loyaltyId: number, data: any) =>
  axiosInstance.post(`/api/loyalty/${loyaltyId}/reports`, data).then(res => res.data);

export const apiExportLoyaltyReportCSV = (loyaltyId: number, data: any) =>
  axiosInstance.post(`/api/loyalty/${loyaltyId}/reports/export/csv`, data, { responseType: 'blob' });

export const apiExportLoyaltyReportPDF = (loyaltyId: number, data: any) =>
  axiosInstance.post(`/api/loyalty/${loyaltyId}/reports/export/pdf`, data, { responseType: 'blob' });

// Export Analytics PDF/CSV
export const apiExportSalesTrendsCSV = (data: any) =>
  axiosInstance.post('/api/analytics/salesTrends/export/csv', data, { responseType: 'blob' });

export const apiExportProductPerformanceCSV = (data: any) =>
  axiosInstance.post('/api/analytics/product-performance/export/csv', data, { responseType: 'blob' });

export const apiExportProductPerformancePDF = (data: any) =>
  axiosInstance.post('/api/analytics/product-performance/export/pdf', data, { responseType: 'blob' });

// Expense Reports
export const apiGetExpenseReports = (data: any) =>
  axiosInstance.post('/api/expense-reports', data).then(res => res.data);
export const apiExportExpenseReportPDF = (data: any) =>
  axiosInstance.post('/api/expense-reports/export/pdf', data, { responseType: 'blob' });
export const apiExportExpenseReportCSV = (data: any) =>
  axiosInstance.post('/api/expense-reports/export/csv', data, { responseType: 'blob' });
export const apiDownloadExpenseReport = (fileName: string) =>
  axiosInstance.get(`/api/expense-report/download/${fileName}`, { responseType: 'blob' });

// Financial Summary
export const apiGetFinancialSummaryQuarterly = (data: any) =>
  axiosInstance.post('/api/financial-summary/quarterly', data).then(res => res.data);
export const apiExportFinancialSummaryQuarterlyPDF = (data: any) =>
  axiosInstance.post('/api/financial-summary/quarterly/export/pdf', data, { responseType: 'blob' });
export const apiExportFinancialSummaryQuarterlyCSV = (data: any) =>
  axiosInstance.post('/api/financial-summary/quarterly/export/csv', data, { responseType: 'blob' });
export const apiGetFinancialSummaryMonthly = (data: any) =>
  axiosInstance.post('/api/financial-summary/monthly', data).then(res => res.data);
export const apiExportFinancialSummaryMonthlyPDF = (data: any) =>
  axiosInstance.post('/api/financial-summary/monthly/export/pdf', data, { responseType: 'blob' });
export const apiExportFinancialSummaryMonthlyCSV = (data: any) =>
  axiosInstance.post('/api/financial-summary/monthly/export/csv', data, { responseType: 'blob' });
export const apiGetFinancialSummaryCustom = (data: any) =>
  axiosInstance.post('/api/financial-summary/custom', data).then(res => res.data);
export const apiExportFinancialSummaryCustomPDF = (data: any) =>
  axiosInstance.post('/api/financial-summary/custom/export/pdf', data, { responseType: 'blob' });
export const apiExportFinancialSummaryCustomCSV = (data: any) =>
  axiosInstance.post('/api/financial-summary/custom/export/csv', data, { responseType: 'blob' });
export const apiDownloadFinancialSummary = (fileName: string) =>
  axiosInstance.get(`/api/financial-summary/download/${fileName}`, { responseType: 'blob' });

// Order Volume Overview
export const apiGetOrderVolumeOverview = (data: any) =>
  axiosInstance.post('/api/admin/report/orderVolumeOverview', data).then(res => res.data);

export const apiExportOrderVolumeOverviewCSV = (data: any) =>
  axiosInstance.post('/api/admin/report/orderVolumeOverview/export/csv', data, { responseType: 'blob' });

export const apiExportOrderVolumeOverviewPDF = (data: any) =>
  axiosInstance.post('/api/admin/report/orderVolumeOverview/export/pdf', data, { responseType: 'blob' }); 