import { ApiService } from "./apiService.ts";
import AxiosInstance from "../../utils/modules/axiosInstance.ts";

export const paymentApi = new ApiService<
    any,
    any,
    any,
    any
>();

const mainEndpoint = '/api/payment';

export const apiCreateVietQrPayment = async (): Promise<any | null> => {
    const response = await paymentApi.customPost(
        `${mainEndpoint}/create-vietqr`
    );

    if (response) {
        return response.data;
    } else {
        return null;
    }
};

export const apiCheckPaymentStatus = async (): Promise<any> => {
    const response = await AxiosInstance.get(`${mainEndpoint}/status`);
    return response.data?.data;
};

export const apiProcessCashPayment = async (cashAmount: number): Promise<boolean> => {
    const response = await AxiosInstance.post('/api/payment/cash', undefined, { params: { cashAmount } });
    return response.data?.statusCode === 200;
};

// Legacy exports for backward compatibility (redirect to new API)
export const apiCreateVNPayUrl = apiCreateVietQrPayment;
