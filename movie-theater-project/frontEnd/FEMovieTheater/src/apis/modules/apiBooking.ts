import { toast } from "react-toastify";

export const bookingApi = new ApiService<
    BookingSeatsRequest,
    BookingSeatsRequest,
    any>();

import {
    BookingDetailLastestResponse,
    BookingDetailResponse,
    BookingFoodsRequest,
    BookingSeatsRequest,
    BookingStatusResponse, MyBookingResponse, BookingQRCodeResponse, VerifyBookingResponse
} from "../../interfaces/modules/booking.ts";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import { ApiService } from "./apiService.ts";
const mainEndpoint = "/api/booking"


export const apiCreateBooking: (data: BookingSeatsRequest) => Promise<BookingStatusResponse | null>
    = async (data: BookingSeatsRequest) => {
        const response = await bookingApi.customPost(`${mainEndpoint}`, data);
        if (response?.statusCode === 200) {
            toast.success(response.message);
            return response.data;
        } else {
            toast.error(response?.message);
            return null;
        }
    }

export const apiCreateFoodBooking: (data: BookingFoodsRequest, bookingId?: string) => Promise<BookingStatusResponse | null>
    = async (data: BookingFoodsRequest, bookingId?: string) => {
        let url = `${mainEndpoint}/food-only`
        if (bookingId) {
            url += `?bookingId=${bookingId}`
        }
        const response = await bookingApi.customPost(url, data);
        if (response?.statusCode === 201) {
            // toast.success(response.message);
            return response.data;
        } else {
            // toast.error(response?.message);
            return null;
        }
    }

export const apiConfirmBooking = async (
    phone: string | null,
    promotionId?: number | null,
    couponCode?: null | string | undefined,
    usePoint?: number | null
): Promise<boolean> => {
    let url = `${mainEndpoint}/confirm?`;

    if (phone) {
        url += `phone=${phone}`;
    }

    if (promotionId) {
        url += `&promotionId=${promotionId}`;
    } else if (couponCode) {
        url += `&couponCode=${encodeURIComponent(couponCode)}`;
    }

    if (usePoint) {
        url += `&pointsToUse=${usePoint}`
    }

    const response = await bookingApi.customPost(url);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return true;
    } else {
        // toast.error(response?.message);
        return false;
    }
};

export const apiPreviewBooking: () => Promise<BookingDetailResponse | 'NO_PENDING_BOOKING_FOUND'>
    = async () => {
        const response = await bookingApi.customGet(`${mainEndpoint}/preview`);
        if (response?.statusCode === 200) {
            return response.data;
        } else if (response?.message.includes("No pending booking found")) {
            return 'NO_PENDING_BOOKING_FOUND';
        } else {
            // toast.error(response?.message);
            return null;
        }
    }

export const apiCancelBooking: () => Promise<boolean>
    = async () => {
        const response = await bookingApi.customDelete(`${mainEndpoint}/cancel`);
        return response?.statusCode === 200;
    }

export const apiGetMyBookings = async (): Promise<MyBookingResponse[] | null> => {
    const response = await bookingApi.customGet(`${mainEndpoint}/my-bookings`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        return null;
    }
};

export const apiGetLastestBooking = async (): Promise<BookingDetailLastestResponse | null> => {
    const response = await bookingApi.customGet(`${mainEndpoint}/latest-paid`);
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        return null;
    }
};

export const apiGetBookingQRCode = async (
    bookingId: string,
    mode: 'link' | 'data' = 'link'
): Promise<BookingQRCodeResponse | null> => {
    try {
        const response = await fetch(`/api/booking/${bookingId}/qr?mode=${mode}`);
        if (response.ok) {
            return await response.blob();
        } else {
            toast.error("Không thể lấy QR code");
            return null;
        }
    } catch (e) {
        toast.error("Lỗi khi lấy QR code");
        return null;
    }
};

export const apiVerifyBookingByLink = async (bookingId: string): Promise<VerifyBookingResponse | null> => {
    const response = await bookingApi.customGet(`${mainEndpoint}/verify/${bookingId}`);
    if (response?.statusCode === 200) {
        return response;
    } else {
        toast.error(response?.message);
        return null;
    }
};

export const apiScanBooking = async (bookingId: string) => {
    // Đúng với backend: POST /api/booking/scan-qr?bookingId=...
    const response = await bookingApi.customPost(`/api/booking/scan-qr?bookingId=${bookingId}`);
    return response;
};

export const apiGetApplicablePromotions = async (userId?: string): Promise<PromotionResponse[] | null> => {
    let url = `${mainEndpoint}/applicable-promotions`;
    if (userId) {
        url += `?userId=${userId}`;
    }
    const response = await bookingApi.customGet(url);
    if (response?.statusCode === 200) {
        return response.data.promotions;
    } else {
        toast.error(response?.message);
        return null;
    }
};

export const apiCleanupExpiredBookings = async (): Promise<boolean> => {
    const response = await bookingApi.customPost(`${mainEndpoint}/cleanup-expired`);
    if (response?.statusCode === 200) {
        toast.success(response.message);
        return true;
    } else {
        toast.error(response?.message);
        return false;
    }
};

export const apiGetPriceBooking = async (couponCode?: string, promotionId?: string, pointsToUse?: string, phone?: string | null): Promise<number> => {
    
    let url = `${mainEndpoint}/getPriceBooking?`;

    if (phone) {
        url += `phone=${phone}`;
    }

    if (promotionId) {
        url += `&promotionId=${promotionId}`;
    } else if (couponCode) {
        url += `&couponCode=${encodeURIComponent(couponCode)}`;
    }

    if (pointsToUse) {
        url += `&pointsToUse=${pointsToUse}`
    }

    const response = await bookingApi.customPost(`${url}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
        return 0;
    }
};

// AI Booking API functions
export const apiConvertSeatNamesToIds = async (
    showtimeDetailId: number,
    seatNames: string[]
): Promise<Record<string, number> | null> => {
    const response = await bookingApi.customPost(`${mainEndpoint}/convert-seat-names`, {
        showtimeDetailId,
        seatNames
    });
    if (response?.statusCode === 200) {
        return response.data;
    } else {
        toast.error(response?.message || "Failed to convert seat names");
        return null;
    }
};

export const apiCreateAIBooking = async (data: {
    showtimeDetailId: number;
    seatIds: number[];
}): Promise<any | null> => {
    const response = await bookingApi.customPost(`${mainEndpoint}/ai-booking`, data);
    if (response?.statusCode === 201) {
        return response.data;
    } else {
        toast.error(response?.message || "Failed to create AI booking");
        return null;
    }
};