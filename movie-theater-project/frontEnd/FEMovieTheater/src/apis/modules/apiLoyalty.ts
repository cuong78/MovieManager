import { ApiService } from "./apiService";
import {
    LoyaltyResponse,
    LoyaltyTierResponse,
    UpdateTierRequest,
    LoyaltyPointsAdjustmentRequest,
    PaginatedLoyaltyResponse,
    PointHistoryResponse,
    CustomerLoyaltyInfo
} from '../../interfaces/modules/loyalty.ts';
import { toast } from 'react-toastify';
import { ApiResponse } from '../../interfaces/modules/apiResponse.ts';

const loyaltyApi = new ApiService<
    LoyaltyResponse,
    CustomerLoyaltyInfo,
    any,
    any>();

const mainEndpoint = '/api/loyalty';

// Lấy tất cả loyalty programs (admin)
export const apiGetAllLoyaltyPrograms = async (page: number, size: number): Promise<PaginatedLoyaltyResponse | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/programs`, { page, size });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Lấy các loyalty programs khả dụng (member, admin)
export const apiGetAvailableLoyaltyPrograms = async (page: number, size: number): Promise<PaginatedLoyaltyResponse | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/programs/available`, { page, size });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Lấy loyalty info của user (admin, employee)
export const apiGetLoyaltyInfoByUserId = async (userId: string): Promise<CustomerLoyaltyInfo | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/user/${userId}`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Lấy loyalty info của chính mình (member)
export const apiGetLoyaltyInfoByMe = async (): Promise<CustomerLoyaltyInfo | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/me`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Lấy point history của user đã đăng nhập (member)
export const apiGetPointHistoryForAuthUser = async (page: number, size: number): Promise<PointHistoryResponse | null> => {
    const response = await loyaltyApi.customGet(`/api/loyalty/point-history`, { page, size });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Tìm kiếm customer loyalty theo id (admin)
export const apiSearchCustomerById = async (userId: number): Promise<CustomerLoyaltyInfo | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/admin/id/${userId}`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Tìm kiếm customer loyalty theo email (admin)
export const apiSearchCustomerByEmail = async (email: string): Promise<CustomerLoyaltyInfo | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/admin/email`, { email });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Tìm kiếm customer loyalty theo phone (admin)
export const apiSearchCustomerByPhone = async (phone: string): Promise<CustomerLoyaltyInfo | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/admin/phone`, { phone });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Điều chỉnh điểm loyalty (admin)
export const apiAdjustLoyaltyPoints = async (userId: string, data: LoyaltyPointsAdjustmentRequest): Promise<void> => {
    const response = await loyaltyApi.customPost(`${mainEndpoint}/admin/${userId}/adjust-points`, data);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
};

// Lấy point history của user cụ thể (admin)
export const apiGetPointHistoryForUser = async (userId: number, page: number, size: number): Promise<PointHistoryResponse | null> => {
    const response = await loyaltyApi.customGet(`${mainEndpoint}/admin/${userId}/point-history`, { page, size });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Lấy danh sách tier theo loyaltyId (admin)
export const apiGetTiersByLoyaltyId = async (loyaltyId: number): Promise<LoyaltyTierResponse[] | null> => {
    const response = await loyaltyApi.customGet(`/api/LoyaltyTier/${loyaltyId}`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Lấy chi tiết tier (admin)
export const apiGetTierById = async (tierId: number): Promise<LoyaltyTierResponse | null> => {
    const response = await loyaltyApi.customGet(`/api/LoyaltyTier/tier/${tierId}`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
};

// Cập nhật tier (admin)
export const apiUpdateTier = async (tierId: number, data: UpdateTierRequest): Promise<ApiResponse<any> | null> => {
    const response = await loyaltyApi.customPut(`/api/LoyaltyTier/${tierId}`, data);
    if (response?.statusCode === 200) {
        toast.success(response.message);
        return response;
    } else {
        toast.error(response?.message);
        return response;
    }
}; 