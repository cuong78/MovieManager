import { useState, useCallback } from 'react';
import {
    apiGetAllLoyaltyPrograms,
    apiGetAvailableLoyaltyPrograms,
    apiGetLoyaltyInfoByUserId,
    apiGetLoyaltyInfoByMe,
    apiSearchCustomerById,
    apiSearchCustomerByEmail,
    apiSearchCustomerByPhone,
    apiAdjustLoyaltyPoints,
    apiGetTiersByLoyaltyId,
    apiGetTierById,
    apiUpdateTier,
    apiGetPointHistoryForAuthUser,
    apiGetPointHistoryForUser
} from '../../apis/modules/apiLoyalty.ts';
import { LoyaltyResponse, LoyaltyTierResponse, UpdateTierRequest, LoyaltyPointsAdjustmentRequest, PointHistoryResponse, CustomerLoyaltyInfo } from '../../interfaces/modules/loyalty.ts';
import { ApiResponse } from '../../interfaces/modules/apiResponse.ts';

// Lấy danh sách loyalty programs (admin)
export function useLoyaltyList() {
    const [loyalties, setLoyalties] = useState<LoyaltyResponse[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [pageNumber, setPageNumber] = useState(0);
    const [pageSize, setPageSize] = useState(10);

    const fetchAllLoyalties = useCallback(async (page = 0, size = 10) => {
        setIsLoading(true);
        try {
            const response = await apiGetAllLoyaltyPrograms(page, size);
            if (response) {
                setLoyalties(response.content);
                setPageNumber(response.pageNumber);
                setPageSize(response.pageSize);
            }
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { loyalties, isLoading, fetchAllLoyalties, pageNumber, pageSize };
}

// Lấy danh sách loyalty programs khả dụng (member, admin)
export function useAvailableLoyaltyList() {
    const [loyalties, setLoyalties] = useState<LoyaltyResponse[]>([]);
    const [isLoading, setIsLoading] = useState(false);
    const [pageNumber, setPageNumber] = useState(0);
    const [pageSize, setPageSize] = useState(10);

    const fetchAvailableLoyalties = useCallback(async (page = 0, size = 10) => {
        setIsLoading(true);
        try {
            const response = await apiGetAvailableLoyaltyPrograms(page, size);
            if (response) {
                setLoyalties(response.content);
                setPageNumber(response.pageNumber);
                setPageSize(response.pageSize);
            }
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { loyalties, isLoading, fetchAvailableLoyalties, pageNumber, pageSize };
}

// Lấy loyalty info của user (admin, employee)
export function useLoyaltyInfoByUserId() {
    const [loyaltyInfo, setLoyaltyInfo] = useState<CustomerLoyaltyInfo | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const fetchLoyaltyInfo = useCallback(async (userId: string) => {
        setIsLoading(true);
        try {
            const response = await apiGetLoyaltyInfoByUserId(userId);
            setLoyaltyInfo(response);
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { loyaltyInfo, isLoading, fetchLoyaltyInfo };
}

// Lấy loyalty info của chính mình (member)
export function useLoyaltyInfoByMe() {
    const [loyaltyInfo, setLoyaltyInfo] = useState<CustomerLoyaltyInfo | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const fetchLoyaltyInfo = useCallback(async () => {
        setIsLoading(true);
        try {
            const response = await apiGetLoyaltyInfoByMe();
            setLoyaltyInfo(response);
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { loyaltyInfo, isLoading, fetchLoyaltyInfo };
}

// Tìm kiếm customer theo ID (admin)
export function useSearchCustomerById() {
    const [customer, setCustomer] = useState<CustomerLoyaltyInfo | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const search = useCallback(async (userId: number) => {
        setIsLoading(true);
        try {
            const response = await apiSearchCustomerById(userId);
            setCustomer(response);
            return response;
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { customer, isLoading, search };
}

// Tìm kiếm customer theo email (admin)
export function useSearchCustomerByEmail() {
    const [customer, setCustomer] = useState<CustomerLoyaltyInfo | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const search = useCallback(async (email: string) => {
        setIsLoading(true);
        try {
            const response = await apiSearchCustomerByEmail(email);
            setCustomer(response);
            return response;
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { customer, isLoading, search };
}

// Tìm kiếm customer theo phone (admin)
export function useSearchCustomerByPhone() {
    const [customer, setCustomer] = useState<CustomerLoyaltyInfo | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const search = useCallback(async (phone: string) => {
        setIsLoading(true);
        try {
            const response = await apiSearchCustomerByPhone(phone);
            setCustomer(response);
            return response;
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { customer, isLoading, search };
}

// Lấy danh sách tiers theo loyaltyId (admin)
export function useLoyaltyTiers(loyaltyId: number | null) {
    const [tiers, setTiers] = useState<LoyaltyTierResponse[]>([]);
    const [isLoading, setIsLoading] = useState(false);

    const fetchTiers = useCallback(async () => {
        if (!loyaltyId) return;
        setIsLoading(true);
        try {
            const response = await apiGetTiersByLoyaltyId(loyaltyId);
            if (response) {
                setTiers(response);
            }
        } finally {
            setIsLoading(false);
        }
    }, [loyaltyId]);

    return { tiers, isLoading, fetchTiers, setTiers };
}

// Lấy chi tiết tier (admin)
export function useTierDetail(tierId: number | null) {
    const [tier, setTier] = useState<LoyaltyTierResponse | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const fetchTier = useCallback(async () => {
        if (!tierId) return;
        setIsLoading(true);
        try {
            const response = await apiGetTierById(tierId);
            setTier(response);
        } finally {
            setIsLoading(false);
        }
    }, [tierId]);

    return { tier, isLoading, fetchTier };
}

// Cập nhật tier (admin)
export function useUpdateTier() {
    const [isLoading, setIsLoading] = useState(false);

    const updateTier = useCallback(async (tierId: number, data: UpdateTierRequest): Promise<ApiResponse<any> | null> => {
        setIsLoading(true);
        try {
            return await apiUpdateTier(tierId, data);
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { updateTier, isLoading };
}

// Điều chỉnh điểm loyalty
export function useAdjustLoyaltyPoints() {
    const [isLoading, setIsLoading] = useState(false);
    const adjust = useCallback(async (userId: string, data: LoyaltyPointsAdjustmentRequest) => {
        setIsLoading(true);
        try {
            await apiAdjustLoyaltyPoints(userId, data);
        } finally {
            setIsLoading(false);
        }
    }, []);
    return { adjust, isLoading };
}

// Lấy point history của user đã đăng nhập (member)
export function usePointHistoryForAuthUser() {
    const [pointHistory, setPointHistory] = useState<PointHistoryResponse | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const fetchPointHistory = useCallback(async (page = 0, size = 10) => {
        setIsLoading(true);
        try {
            const response = await apiGetPointHistoryForAuthUser(page, size);
            setPointHistory(response);
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { pointHistory, isLoading, fetchPointHistory };
}

// Lấy point history của user cụ thể (admin)
export function usePointHistoryForUser() {
    const [pointHistory, setPointHistory] = useState<PointHistoryResponse | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    const fetchPointHistory = useCallback(async (userId: number, page = 0, size = 10) => {
        setIsLoading(true);
        try {
            const response = await apiGetPointHistoryForUser(userId, page, size);
            setPointHistory(response);
        } finally {
            setIsLoading(false);
        }
    }, []);

    return { pointHistory, isLoading, fetchPointHistory };
} 