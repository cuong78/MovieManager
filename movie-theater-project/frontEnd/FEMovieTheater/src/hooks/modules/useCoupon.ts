import { useState } from 'react';
import {
    apiCreateCoupon,
    apiGetAllCoupons,
    apiGetAvailableCoupons,
    apiGetUnavailableCoupons,
    apiSearchCoupons,
    apiToggleCouponStatus,
    apiUpdateCoupon,
    apiDeleteCoupon,
    apiGetCouponByCode,
    apiGetCouponById,
} from '../../apis/modules/apiCoupon.ts';
import {
    CouponRequest,
    CouponResponse,
} from '../../interfaces/modules/coupon.ts';

/**
 * Hook để quản lý danh sách và tìm kiếm coupon
 */
export const useCouponList = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [coupons, setCoupons] = useState<CouponResponse[]>([]);
    const [page, setPage] = useState(1);
    const [pageSize, setPageSize] = useState(10);
    const [total, setTotal] = useState(0);
    const [searchKeyword, setSearchKeyword] = useState('');

    const fetchAllCoupons = async (pageNum = 1, keyword = '') => {
        setIsLoading(true);
        let res: CouponResponse[] | null = null;
        if (keyword) {
            res = await apiSearchCoupons(keyword, pageNum - 1, pageSize);
        } else {
            res = await apiGetAllCoupons(pageNum - 1, pageSize);
        }
        if (res) {
            setCoupons(res.Coupons);
            setTotal(res.CouponCount);
        }
        setIsLoading(false);
    };

    return {
        isLoading,
        coupons,
        page,
        pageSize,
        total,
        searchKeyword,
        setPage,
        setPageSize,
        setSearchKeyword,
        fetchAllCoupons,
    };
};

/**
 * Hook để tạo, cập nhật, xóa, và kiểm tra coupon
 */
export const useCouponCRUD = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [couponDetail, setCouponDetail] = useState<CouponResponse | null>(null);

    const fetchCreateCoupon = async (data: CouponRequest) => {
        setIsLoading(true);
        await apiCreateCoupon(data);
        setIsLoading(false);
    };

    const fetchUpdateCoupon = async (id: string, data: CouponRequest) => {
        setIsLoading(true);
        await apiUpdateCoupon(Number(id), data);
        setIsLoading(false);
    };

    const fetchDeleteCoupon = async (id: string) => {
        setIsLoading(true);
        await apiDeleteCoupon(Number(id));
        setIsLoading(false);
    };

    const fetchToggleCouponStatus = async (id: string) => {
        setIsLoading(true);
        await apiToggleCouponStatus(Number(id));
        setIsLoading(false);
    };

    const fetchCouponById = async (id: string) => {
        setIsLoading(true);
        const res = await apiGetCouponById(Number(id));
        if (res) {
            setCouponDetail(res);
        }
        setIsLoading(false);
        return res;
    };

    return {
        isLoading,
        couponDetail,
        fetchCreateCoupon,
        fetchUpdateCoupon,
        fetchDeleteCoupon,
        fetchToggleCouponStatus,
        fetchCouponById,
    };
};

export const useAvailableCoupons = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [coupons, setCoupons] = useState<CouponResponse[]>([]);
    const [page, setPage] = useState(1);
    const [pageSize, setPageSize] = useState(10);
    const [total, setTotal] = useState(0);

    const fetchAvailableCoupons = async (pageNum = 1) => {
        setIsLoading(true);
        const res = await apiGetAvailableCoupons(pageNum - 1, pageSize);
        if (res) {
            setCoupons(res.Coupons);
            setTotal(res.CouponCount);
        }
        setIsLoading(false);
    };

    return {
        isLoading,
        coupons,
        page,
        pageSize,
        total,
        setPage,
        setPageSize,
        fetchAvailableCoupons,
    };
};

/**
 * Hook để lấy danh sách coupon đã hết hạn/đã hết lượt (ROLE_ADMIN)
 */
export const useUnavailableCoupons = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [coupons, setCoupons] = useState<CouponResponse[]>([]);
    const [page, setPage] = useState(1);
    const [pageSize, setPageSize] = useState(10);
    const [total, setTotal] = useState(0);

    const fetchUnavailableCoupons = async (pageNum = 1) => {
        setIsLoading(true);
        const res = await apiGetUnavailableCoupons(pageNum - 1, pageSize);
        if (res) {
            setCoupons(res.Coupons);
            setTotal(res.CouponCount);
        }
        setIsLoading(false);
    };

    return {
        isLoading,
        coupons,
        page,
        pageSize,
        total,
        setPage,
        setPageSize,
        fetchUnavailableCoupons,
    };
};

/**
 * Hook để khách hàng kiểm tra coupon theo code
 */
export const useCouponCheck = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [coupon, setCoupon] = useState<CouponResponse | null>(null);
    const [error, setError] = useState<string | null>(null);

    const checkCoupon = async (code: string) => {
        setIsLoading(true);
        setError(null);
        const res = await apiGetCouponByCode(code);
        if (res) {
            setCoupon(res);
            return res;
        } else {
            setCoupon(null);
            setError('Coupon không hợp lệ hoặc đã hết hiệu lực');
        }
        setIsLoading(false);
        return null;
    };

    return {
        isLoading,
        coupon,
        error,
        checkCoupon,
    };
};