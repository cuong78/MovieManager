import axiosInstance from '../../utils/modules/axiosInstance.ts';

// Dashboard APIs
export const apiGetDashboardStats = (data: any) =>
  axiosInstance.post('/api/admin/dashboard/stats', data).then(res => res.data);

export const apiGetDashboardRevenue = (data: any) =>
  axiosInstance.post('/api/admin/report/revenue', data).then(res => res.data);

// Loyalty Report APIs
export const apiGetLoyaltyReport = (loyaltyId: number, data: any) =>
  axiosInstance.post(`/api/loyalty/${loyaltyId}/reports`, data).then(res => res.data);

export const apiExportLoyaltyReportCSV = (loyaltyId: number, data: any) =>
  axiosInstance.post(`/api/loyalty/${loyaltyId}/reports/export/csv`, data, { responseType: 'blob' });

export const apiExportLoyaltyReportPDF = (loyaltyId: number, data: any) =>
  axiosInstance.post(`/api/loyalty/${loyaltyId}/reports/export/pdf`, data, { responseType: 'blob' });

// Order Volume Overview APIs
export const apiGetOrderVolumeOverview = (data: any) =>
  axiosInstance.post('/api/admin/report/orderVolumeOverview', data).then(res => res.data);
