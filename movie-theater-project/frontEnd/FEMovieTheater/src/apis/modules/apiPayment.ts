import { ApiService } from "./apiService.ts";
import AxiosInstance from "../../utils/modules/axiosInstance.ts";

export const paymentApi = new ApiService<
    any,
    any,
    any,
    any
>();

const mainEndpoint = '/api/payment';

export const apiCreateVNPayUrl = async (): Promise<string | null> => {
    const response = await paymentApi.customPost(
        `${mainEndpoint}/create-vnpay-url`
    );

    if (response) {
        return response.data.vnpayUrl;
    } else {
        return null;
    }
};

export const apiSendVnpayReturnData = async (
    query: Record<string, string>
): Promise<boolean> => {
    const response = await AxiosInstance.get('/api/payment/vnpay-return', { params: query });
    // console.log(response)
    // console.log(response.data)
    // console.log(response.data.RspCode)
    return response.data.RspCode === "00";
};

export const apiSendVnpayIPNData = async (
    query: Record<string, string>
): Promise<boolean> => {
    const response = await AxiosInstance.get('/api/payment/vnpay-ipn', { params: query });
    return response.data.RspCode === "00";
};

export const apiProcessCashPayment = async (cashAmount: number): Promise<boolean> => {
    const response = await AxiosInstance.post('/api/payment/cash', undefined, { params: { cashAmount } });
    return response.data?.statusCode === 200;
};
