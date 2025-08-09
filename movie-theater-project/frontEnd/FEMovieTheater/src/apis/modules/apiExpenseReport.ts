import { ApiService } from "./apiService";
import { toast } from "react-toastify";
import {
    ExpenseReportRequest,
    ExpenseReportResponse,
} from "../../interfaces/modules/expenseReport.ts";

const expenseApi = new ApiService<any, any, any, any>();
const mainEndpoint = "/api/expense-reports";

export const apiGenerateExpenseReport = async (
    data: ExpenseReportRequest
): Promise<ExpenseReportResponse | null | undefined> => {
    const response = await expenseApi.customPost(mainEndpoint, data);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message || "Không thể tạo báo cáo chi phí");
    }
};

export const apiExportExpensePdf = async (
    data: ExpenseReportRequest
): Promise<Blob | undefined> => {
    const response = await expenseApi.customExport(`${mainEndpoint}/export/pdf`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export PDF thất bại.");
    }
};

export const apiExportExpenseCsv = async (
    data: ExpenseReportRequest
): Promise<Blob | undefined> => {
    const response = await expenseApi.customExport(`${mainEndpoint}/export/csv`, data, {
        responseType: "blob"
    });
    if (response instanceof Blob) {
        return response;
    } else {
        toast.error("Export CSV thất bại.");
    }
}; 