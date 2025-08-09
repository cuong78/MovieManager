import { ApiService } from "./apiService";
import { toast } from "react-toastify";
import {
    MonthlyFinancialSummaryRequest,
    MonthlyFinancialSummaryResponse,
    QuarterlyFinancialSummaryRequest,
    QuarterlyFinancialSummaryResponse,
    CustomDateRangeFinancialSummaryRequest,
    CustomDateRangeFinancialSummaryResponse
} from "../../interfaces/modules/financialSummary.ts";

const financialApi = new ApiService<any, any, any, any>();
const financialEndpoint = "/api/financial-summary";

// Monthly Financial Summary
export const apiGenerateMonthlySummary = async (
    data: MonthlyFinancialSummaryRequest
): Promise<MonthlyFinancialSummaryResponse | null | undefined> => {
    const response = await financialApi.customPost(`${financialEndpoint}/monthly`, data);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message || "Không thể tạo báo cáo tài chính tháng");
    }
};

export const apiExportMonthlyPdf = async (
    data: MonthlyFinancialSummaryRequest
): Promise<Blob | undefined> => {
    const response = await financialApi.customExport(`${financialEndpoint}/monthly/export/pdf`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export PDF thất bại.");
    }
};

export const apiExportMonthlyCsv = async (
    data: MonthlyFinancialSummaryRequest
): Promise<Blob | undefined> => {
    const response = await financialApi.customExport(`${financialEndpoint}/monthly/export/csv`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export CSV thất bại.");
    }
};

// Quarterly Financial Summary
export const apiGenerateQuarterlySummary = async (
    data: QuarterlyFinancialSummaryRequest
): Promise<QuarterlyFinancialSummaryResponse | null | undefined> => {
    const response = await financialApi.customPost(`${financialEndpoint}/quarterly`, data);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message || "Không thể tạo báo cáo tài chính quý");
    }
};

export const apiExportQuarterlyPdf = async (
    data: QuarterlyFinancialSummaryRequest
): Promise<Blob | undefined> => {
    const response = await financialApi.customExport(`${financialEndpoint}/quarterly/export/pdf`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export PDF thất bại.");
    }
};

export const apiExportQuarterlyCsv = async (
    data: QuarterlyFinancialSummaryRequest
): Promise<Blob | undefined> => {
    const response = await financialApi.customExport(`${financialEndpoint}/quarterly/export/csv`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export CSV thất bại.");
    }
};

// Custom Date Range Financial Summary
export const apiGenerateCustomSummary = async (
    data: CustomDateRangeFinancialSummaryRequest
): Promise<CustomDateRangeFinancialSummaryResponse | null | undefined> => {
    const response = await financialApi.customPost(`${financialEndpoint}/custom`, data);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message || "Không thể tạo báo cáo tài chính tùy chỉnh");
    }
};

export const apiExportCustomPdf = async (
    data: CustomDateRangeFinancialSummaryRequest
): Promise<Blob | undefined> => {
    const response = await financialApi.customExport(`${financialEndpoint}/custom/export/pdf`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export PDF thất bại.");
    }
};

export const apiExportCustomCsv = async (
    data: CustomDateRangeFinancialSummaryRequest
): Promise<Blob | undefined> => {
    const response = await financialApi.customExport(`${financialEndpoint}/custom/export/csv`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export CSV thất bại.");
    }
}; 