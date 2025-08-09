export interface PromotionResponse {
    promotionId: number;
    title: string;
    startDate: string;
    endDate: string;
    discountValue: number;
    minimumOrderValue: number;
    description: string;
    imageUrl: string;
    status: boolean;
    requiredLoyaltyTierId?: number;
}

export interface PromotionDataResponse {
    Promotions: PromotionResponse[]
    PromotionCount: number
}

export interface PromotionDetailResponse {
    promotionId: number;
    title: string;
    startDate: string;
    endDate: string;
    discountValue: number;
    minimumOrderValue: number;
    description: string;
    imageUrl: string;
    status: boolean;
    requiredLoyaltyTierId?: number;
}

export interface AddPromotionRequest {
    title: string;
    startDate: string;
    endDate: string;
    discountType: string;
    discountValue: number;
    minimumOrderValue: number;
    description: string;
    imageUrl: string;
    requiredLoyaltyTierId?: number;
}

export interface UpdatePromotionRequest {
    title: string;
    startDate: string;
    endDate: string;
    discountType: string;
    discountValue: number;
    minimumOrderValue: number;
    description: string;
    imageUrl: string;
    requiredLoyaltyTierId?: number;
}