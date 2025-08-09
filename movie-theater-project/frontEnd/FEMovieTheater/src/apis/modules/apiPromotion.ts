import { ApiService } from "./apiService";
import {
    AddPromotionRequest,
    PromotionDetailResponse,
    PromotionResponse,
    UpdatePromotionRequest,
    PromotionDataResponse
} from "../../interfaces/index.ts";
import { toast } from "react-toastify";
import {movieApi} from "./apiMovie.ts";

export const promotionApi = new ApiService<
    PromotionResponse,
    PromotionDetailResponse,
    AddPromotionRequest,
    UpdatePromotionRequest>();

const mainEndpoint = "/api/promotions"


// CRUD
export const apiGetPromotionsById : (id: string) => Promise<PromotionDetailResponse | null | undefined>
    = async (id: string) => {
    const response = await promotionApi.getById(id, mainEndpoint);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
}

export const apiCreatePromotion: (data: AddPromotionRequest) => Promise<void>
    = async (data: AddPromotionRequest) => {
    const response = await promotionApi.create(data, mainEndpoint)
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiUpdatePromotion: (promotion_id: string, data: UpdatePromotionRequest) => Promise<void>
    = async (promotion_id: string, data: UpdatePromotionRequest) => {
    const response = await promotionApi.update(promotion_id, data, mainEndpoint);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiDeletePromotion: (promotion_id: string) => Promise<void>
    = async (promotion_id: string) => {
    const response = await promotionApi.delete(promotion_id, mainEndpoint);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

// Custom

export const apiGetAllPromotions: (page: number, size: number) => Promise<PromotionDataResponse | null | undefined>
    = async (page: number, size: number) => {
    const response = await promotionApi.customGet(`${mainEndpoint}/getAll?page=${page}&size=${size}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
    }
}


export const apiGetAvailablePromotions: () => Promise<PromotionDataResponse | null | undefined>
    = async () => {
    const response = await promotionApi.customGet(`${mainEndpoint}/Available`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
    }
}

export const apiGetUnavailablePromotions: () => Promise<PromotionDataResponse | null | undefined>
    = async () => {
    const response = await promotionApi.customGet(`${mainEndpoint}/Unavailable`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
    }
}

export const apiGetUpcomingOrAvailablePromotions: () => Promise<PromotionDataResponse | null | undefined>
    = async () => {
    const response = await promotionApi.customGet(`${mainEndpoint}/UpcomingOrAvailable`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
    }
}

// export const apiGetPageCount: (size: number) => Promise<number | null | undefined> = async (size) => {
//     const response = await movieApi.customGet(`${mainEndpoint}/page-count`, { size });
//     if (response?.statusCode === 200) {
//         // toast.success(response.message);
//         return response.data;
//     } else {
//         toast.error(response?.message);
//         return null;
//     }
// }

export const apiToggleStatus: (movie_id: string) => Promise<void> = async (movie_id: string) => {
    const response = await movieApi.customPatch(`${mainEndpoint}/toggleStatus/${movie_id}`);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiSearchPromotions: (keyword: string, page: number, size: number) => Promise<PromotionDataResponse | null | undefined>
    = async (keyword: string, page: number, size: number) => {
    const response = await movieApi.customGet(`${mainEndpoint}/search?keyword=${keyword}&page=${page}&size=${size}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
};
