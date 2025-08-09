export interface UserResponse {
    userId: string;
    username: string;
    email: string;
    identity_Card: string;
    fullName: string;
    phone: string;
    address: string;
    dateOfBirth: string;
    status: string;
    roles: string[];
}

export interface CustomerDetailedResponse extends UserResponse {
    identityCard: string;
    loyaltyTier: string;
    bookingCount: number;
    totalSpending: number;
    lastOrderDate: string;
}

export type Gender = 'MALE' | 'FEMALE' | 'OTHER';

export interface UserUpdateInfoRequest {
    fullName: string;
    password?: string;
    dateOfBirth: string;
    gender: Gender;
    email: string;
    identityCard: string;
    phone: string;
    address: string;
}

export interface UserInfoResponse {
    userId: string;
    fullName: string;
    email: string;
    identityCard: string;
}

export interface CustomerFilterRequest {
    keyword?: string;
    loyaltyTier?: string;
    minBookingCount?: number;
    maxBookingCount?: number;
    minTotalSpending?: number;
    maxTotalSpending?: number;
    sortBy?: string;
    sortDirection?: string;
    page?: number;
    size?: number;
}

export interface CustomerSummaryResponse {
    userId: string;
    username: string;
    email: string;
    fullName: string;
    phone: string;
    status: string;
    totalBookings: number;
    totalSpent: number;
    lastBookingDate?: string;
}

export interface FilterResponse {
    content: CustomerSummaryResponse[];
    currentPage: number;
    totalItems: number;
    totalPages: number;
}



export interface FilterDetailedResponse {
    content: CustomerDetailedResponse[];
    currentPage: number;
    totalItems: number;
    totalPages: number;
}
