// src/interfaces/coupon.ts

/**
 * Body gửi lên khi tạo hoặc cập nhật coupon
 */
export interface CouponRequest {
    name: string;
    code?: string;               // nếu để trống thì BE sẽ tự sinh, còn không thì dùng code này
    discountValue: number;       // phần trăm, ví dụ 10.5 => 10.5%
    expirationDate?: string;     // ISO datetime, ví dụ "2025-12-31T23:59:59"
    usageLimit?: number;         // số lần sử dụng tối đa
}

/**
 * Định nghĩa object Coupon trả về từ BE
 */
export interface CouponResponse {
    id: string;
    name: string;
    code: string;
    discountValue: number;       // phần trăm
    expirationDate?: string;     // ISO datetime hoặc undefined
    usageLimit?: number;
    usageCount: number;
    status: boolean;             // true = active, false = inactive
}

/**
 * Wrapper chung của API trả về cho mọi endpoint
 */
export interface ResponseObject<T> {
    statusCode: number;
    message: string;
    data: T;
}

/**
 * Dùng cho các endpoint trả về danh sách (paging)
 */
export interface PagingResponse<T> {
    content: T[];                // mảng items
    page: number;                // trang hiện tại (zero-based)
    size: number;                // số item mỗi trang
    totalElements: number;       // tổng số phần tử
    totalPages: number;          // tổng số trang
}
