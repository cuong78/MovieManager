import { toast } from "react-toastify";
import { ApiService } from "./apiService";
import {
    CouponRequest,
    CouponResponse,

} from "../../interfaces/modules/coupon.ts";

const mainEndpoint = "/api/coupons";

const couponApi = new ApiService<
    CouponRequest,
    CouponRequest,
    any
>();

/**
 * Tạo coupon mới (ROLE_ADMIN)
 */
export const apiCreateCoupon = async (
    data: CouponRequest
): Promise<CouponResponse | null> => {
    const res = await couponApi.customPost(mainEndpoint, data);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

/**
 * Lấy tất cả coupon (ROLE_ADMIN), trả về paging
 */
export const apiGetAllCoupons = async (
    page = 0,
    size = 10
): Promise<CouponResponse[] | null> => {
    const res = await couponApi.customGet(
        `${mainEndpoint}?page=${page}&size=${size}`
    );
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

/**
 * Lấy coupon còn hiệu lực (ROLE_ADMIN)
 */
export const apiGetAvailableCoupons = async (
    page = 0,
    size = 10
): Promise<CouponResponse[] | null> => {
    const res = await couponApi.customGet(
        `${mainEndpoint}/getAvailable?page=${page}&size=${size}`
    );
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

/**
 * Lấy coupon đã hết hạn hoặc hết lượt (ROLE_ADMIN)
 */
export const apiGetUnavailableCoupons = async (
    page = 0,
    size = 10
): Promise<CouponResponse[] | null> => {
    const res = await couponApi.customGet(
        `${mainEndpoint}/getUnavailable?page=${page}&size=${size}`
    );
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

/**
 * Tìm coupon theo keyword (ROLE_ADMIN)
 */
export const apiSearchCoupons = async (
    keyword: string,
    page = 0,
    size = 10
): Promise<CouponResponse[] | null> => {
    const res = await couponApi.customGet(
        `${mainEndpoint}/search?keyword=${encodeURIComponent(keyword)}&page=${page}&size=${size}`
    );
    if (res?.statusCode === 200) {

        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

/**
 * Bật/tắt trạng thái coupon (ROLE_ADMIN)
 */
export const apiToggleCouponStatus = async (
    id: number
): Promise<boolean> => {
    const res = await couponApi.customPatch(`${mainEndpoint}/${id}`);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return true;
    } else {
        toast.error(res?.message);
        return false;
    }
};

/**
 * Cập nhật coupon (ROLE_ADMIN)
 */
export const apiUpdateCoupon = async (
    id: number,
    data: CouponRequest
): Promise<CouponResponse | null> => {
    const res = await couponApi.customPut(`${mainEndpoint}/${id}`, data);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

/**
 * Xóa coupon (ROLE_ADMIN)
 */
export const apiDeleteCoupon = async (
    id: number
): Promise<boolean> => {
    const res = await couponApi.customDelete(`${mainEndpoint}/${id}`);
    if (res?.statusCode === 200) {
        toast.success(res.message);
        return true;
    } else {
        toast.error(res?.message);
        return false;
    }
};

/**
 * Lấy coupon theo ID (ROLE_ADMIN)
 */
export const apiGetCouponById = async (
    id: number
): Promise<CouponResponse | null> => {
    const res = await couponApi.customGet(`${mainEndpoint}/${id}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        toast.error(res?.message);
        return null;
    }
};

/**
 * Kiểm tra coupon theo code (khách hàng dùng)
 */
export const apiGetCouponByCode = async (
    code: string
): Promise<CouponResponse | null> => {
    const res = await couponApi.customGet(`${mainEndpoint}/check?code=${encodeURIComponent(code)}`);
    if (res?.statusCode === 200) {
        return res.data;
    } else {
        // toast.error(res?.message);
        return null;
    }
};
