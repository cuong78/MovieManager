export interface LoginResponse {
    token: string;
    refreshToken: string;
}

export interface LoginRequest {
    username: string;
    password: string;
}

export interface RegisterRequest {
    username: string;
    password: string;
    confirmPassword: string;
    fullName: string;
    dateOfBirth: string;
    gender: string;
    email: string;
    identityCard: string;
    phone: string;
    address: string;
}

export type Permission =
    | "BOOKING_MANAGE"
    | "SCHEDULE_MANAGE"
    | "ROLE_MANAGE"
    | "MOVIE_MANAGE"
    | "USER_MANAGE"
    | "REPORT_VIEW"
    | "EMPLOYEE_MANAGE"
    | "PROMOTION_MANAGE"
    | "COUPON_MANAGE"
    | "CINEMAROOM_MANAGE"
    | "SHOWTIME_MANAGE"
    | "LOYALTY_MANAGE"
    | "PERMISSION_MANAGE"
    | "FOOD_MANAGE"
    | "SHOWTIME_DETAIL_MANAGE";

export interface Role {
    name: "ROLE_ADMIN" | "ROLE_MEMBER" | "ROLE_EMPLOYEE" | "ROLE_MANAGER"
};

export interface DecodedToken {
    tokenVersion: number;
    permissions: Permission[];
    roles: string[];
    fullName: string;
    email: string;
    username: string;
    iat: number;
    exp: number;
}

// export interface RegisterResponse {
//     user: User;
//     token: string;
//     message: string;
// }
//
// export interface GoogleLoginRequest {
//     idToken: string;
// }

export interface AuthContextType {
    user: DecodedToken | null;
    isAuthenticated: boolean;
    handleDecodeToken: (token: string, refreshToken: string) => boolean;
    handleLogout: () => void;
    authLoading: boolean;
}
