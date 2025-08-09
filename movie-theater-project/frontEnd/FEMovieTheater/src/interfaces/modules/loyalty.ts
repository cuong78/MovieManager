// Loyalty program
export interface LoyaltyResponse {
    id: number;
    programName: string;
    description: string;
    status: 'ACTIVE' | 'INACTIVE' | 'DRAFT' | 'ARCHIVED';
    startDate: string;
    endDate: string;
}

export interface LoyaltyTierResponse {
    id: number;
    tierName: string;
    thresholdPoints: number;
    discountPercentage: number;
    effectiveFrom: string;
    loyaltyProgramId: number;
}

export interface UpdateTierRequest {
    tierName: string;
    thresholdPoints: number;
    discountPercentage: number;
    effectiveFrom: string;
}

export interface LoyaltyPointsAdjustmentRequest {
    adjustmentType: 'ADD' | 'SUBTRACT';
    pointAmount: number;
    reason: string;
}

export interface CustomerLoyaltyInfo {
    userId: number;
    fullName: string;
    email: string;
    phone: string;
    loyaltyPoints: number;
    currentPoints: number;
    pointsToNextTier: number;
    currentTierName: string | null;
    currentTierDiscount: number | null;
}

export interface PaginatedLoyaltyResponse {
    content: LoyaltyResponse[];
    totalElements: number;
    totalPages: number;
    pageNumber: number;
    pageSize: number;
}

export interface PointHistoryEntry {
    id: number;
    userId: number;
    pointAmount: number;
    adjustmentType: 'ADD' | 'SUBTRACT';
    reason: string;
    createdAt: string;
    createdBy: string;
}

export interface PointHistoryResponse {
    content: PointHistoryEntry[];
    totalElements: number;
    totalPages: number;
    pageNumber: number;
    pageSize: number;
} 