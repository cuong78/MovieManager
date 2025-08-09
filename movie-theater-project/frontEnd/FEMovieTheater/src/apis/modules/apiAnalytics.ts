import { ApiService } from "./apiService";
import { toast } from "react-toastify";
import {
    SalesTrendsRequest,
    SalesTrendsResponse,
    CustomerOrderPatternRequest,
    CustomerOrderPatternResponse,
    ProductPerformanceRequest,
    ProductPerformanceResponse,
} from "../../interfaces/modules/analytics.ts";

const analyticsApi = new ApiService<any, any, any, any>();
const mainEndpoint = "/api/analytics";

export const apiGenerateSalesTrends = async (
    data: SalesTrendsRequest
): Promise<SalesTrendsResponse | null | undefined> => {
    const response = await analyticsApi.customPost(`${mainEndpoint}/salesTrends`, data);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
    }
};

export const apiExportSalesTrendsCsv = async (
    data: SalesTrendsRequest
): Promise<Blob | undefined> => {
    const response = await analyticsApi.customExport(`${mainEndpoint}/salesTrends/export/csv`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export CSV thất bại.");
    }
};

export const apiGenerateCustomerOrderPatterns = async (
    data: CustomerOrderPatternRequest
): Promise<CustomerOrderPatternResponse | null | undefined> => {
    const response = await analyticsApi.customPost(`${mainEndpoint}/customer-order-patterns`, data);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
    }
};

export const apiGenerateProductPerformance = async (
    data: ProductPerformanceRequest
): Promise<ProductPerformanceResponse | null | undefined> => {
    const response = await analyticsApi.customPost(`${mainEndpoint}/product-performance`, data);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
    }
};

export const apiExportProductPerformanceCsv = async (
    data: ProductPerformanceRequest
): Promise<Blob | undefined> => {
    const response = await analyticsApi.customExport(`${mainEndpoint}/product-performance/export/csv`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export CSV thất bại.");
    }
};

export const apiExportProductPerformancePdf = async (
    data: ProductPerformanceRequest
): Promise<Blob | undefined> => {
    const response = await analyticsApi.customExport(`${mainEndpoint}/product-performance/export/pdf`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export PDF thất bại.");
    }
};
