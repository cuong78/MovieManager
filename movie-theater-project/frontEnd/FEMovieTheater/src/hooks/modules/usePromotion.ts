import { useState } from 'react';
import {
    apiCreatePromotion,
    apiDeletePromotion,
    apiGetAllPromotions,
    apiGetPromotionsById,
    apiUpdatePromotion,
    apiToggleStatus,
    apiGetAvailablePromotions,
    apiGetUnavailablePromotions,
    apiGetUpcomingOrAvailablePromotions,
    apiSearchPromotions
} from '../../apis/index.ts';
import {
    AddPromotionRequest,
    PromotionDetailResponse,
    PromotionResponse,
    UpdatePromotionRequest
} from '../../interfaces/index.ts';

interface PromotionListHook {
    isLoading: boolean;
    promotions: PromotionResponse[];
    total: number;
    upcomingOrAvailablePromotions: PromotionResponse[];
    fetchSearchPromotions: (keyword: string, page: number, size: number) => Promise<void>,
    fetchAllPromotions: (page: number, size?: number) => Promise<void>;
    togglePromotionStatus: (promotionId: string) => Promise<void>;
    fetchAvailablePromotions: () => Promise<void>;
    fetchUnavailablePromotions: () => Promise<void>;
    fetchUpcomingOrAvailablePromotions: () => Promise<void>;
}

interface PromotionCRUDHook {
    isLoading: boolean;
    promotionDetail: PromotionDetailResponse | null;
    fetchPromotionDetail: (id: string) => Promise<void>;
    createPromotion: (data: AddPromotionRequest) => Promise<void>;
    updatePromotion: (id: string, data: UpdatePromotionRequest) => Promise<void>;
    deletePromotion: (id: string) => Promise<void>;
}

export const usePromotionList = (): PromotionListHook => {
    const [isLoading, setIsLoading] = useState(false);
    const [promotions, setPromotions] = useState<PromotionResponse[]>([]);
    const [total, setTotal] = useState(0);
    const [upcomingOrAvailablePromotions, setUpcomingOrAvailablePromotions] = useState<PromotionResponse[]>([]);

    const fetchAllPromotions = async (page: number, size: number = 10) => {
        setIsLoading(true);
        try {
            const response = await apiGetAllPromotions(page, size);
            if (response) {
                setPromotions(response.Promotions);
                setTotal(response.PromotionCount);
            }
        } finally {
            setIsLoading(false);
        }
    };

        const fetchSearchPromotions = async  (keyword: string, page: number, size: number = 10) => {
        setIsLoading(true);
        try {
            const response = await apiSearchPromotions(keyword, page, size);
            if (response) {
                setPromotions(response.Promotions);
                setTotal(response.PromotionCount);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchUpcomingOrAvailablePromotions = async () => {
        setIsLoading(true);
        try {
            const response = await apiGetUpcomingOrAvailablePromotions();
            if (response) {
                setUpcomingOrAvailablePromotions(response.Promotions);
                setTotal(response.PromotionCount);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const togglePromotionStatus = async (promotionId: string) => {
        setIsLoading(true);
        try {
            await apiToggleStatus(promotionId);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchAvailablePromotions = async () => {
        setIsLoading(true);
        try {
            const response = await apiGetAvailablePromotions();
            if (response) {
                setPromotions(response.Promotions);
                                setTotal(response.PromotionCount);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchUnavailablePromotions = async () => {
        setIsLoading(true);
        try {
            const response = await apiGetUnavailablePromotions();
            if (response) {
                setPromotions(response.Promotions);
                                setTotal(response.PromotionCount);
            }
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        promotions,
        total,
        upcomingOrAvailablePromotions,
        fetchSearchPromotions,
        fetchAllPromotions,
        togglePromotionStatus,
        fetchAvailablePromotions,
        fetchUnavailablePromotions,
        fetchUpcomingOrAvailablePromotions
    };
};

export const usePromotionCRUD = (): PromotionCRUDHook => {
    const [isLoading, setIsLoading] = useState(false);
    const [promotionDetail, setPromotionDetail] = useState<PromotionDetailResponse | null>(null);

    const fetchPromotionDetail = async (id: string) => {
        setIsLoading(true);
        try {
            const data = await apiGetPromotionsById(id);
            if (data) {
                setPromotionDetail(data);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const createPromotion = async (data: AddPromotionRequest) => {
        setIsLoading(true);
        try {
            await apiCreatePromotion(data);
        } finally {
            setIsLoading(false);
        }
    };

    const updatePromotion = async (id: string, data: UpdatePromotionRequest) => {
        setIsLoading(true);
        try {
            await apiUpdatePromotion(id, data);
        } finally {
            setIsLoading(false);
        }
    };

    const deletePromotion = async (id: string) => {
        setIsLoading(true);
        try {
            await apiDeletePromotion(id);
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        promotionDetail,
        fetchPromotionDetail,
        createPromotion,
        updatePromotion,
        deletePromotion
    };
};
