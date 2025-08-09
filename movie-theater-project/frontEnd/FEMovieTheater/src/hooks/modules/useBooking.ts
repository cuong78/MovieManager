import { useEffect, useState } from "react";
import {
    BookingDetailLastestResponse,
    BookingDetailResponse,
    BookingFoodsRequest,
    BookingSeatsRequest,
    MyBookingResponse,
    BookingQRCodeResponse,
    VerifyBookingResponse,
    ScanBookingResponse
} from "../../interfaces/modules/booking.ts";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import {
    apiCancelBooking,
    apiCreateBooking,
    apiCreateFoodBooking, apiGetLastestBooking,
    apiGetMyBookings,
    apiPreviewBooking,
    apiGetBookingQRCode,
    apiVerifyBookingByLink,
    apiScanBooking,
    apiGetApplicablePromotions,
    apiCleanupExpiredBookings
} from "../../apis/modules/apiBooking.ts";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

export const useBooking = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [bookingDetail, setBookingDetail] = useState<BookingDetailResponse>();
    const navigate = useNavigate();

    const fetchBookingDetail = async () => {
        try {
            setIsLoading(true);
            const response = await apiPreviewBooking();

            if (response === "NO_PENDING_BOOKING_FOUND") {
                toast.warning("Không tìm thấy đơn hàng cần xác nhận.");
                navigate("/home");
            } else if (response) {
                setBookingDetail(response);
            }
        } catch (error) {
            toast.error("Lỗi khi lấy thông tin đơn hàng.");
            console.error(error);
        } finally {
            setIsLoading(false);
        }
    };

    const createNewBooking = async (data: BookingSeatsRequest) => {
        try {
            setIsLoading(true);
            return await apiCreateBooking(data);
        } finally {
            setIsLoading(false);
        }
    };

    const createNewFoodBooking = async (data: BookingFoodsRequest, bookingId?: string) => {
        try {
            setIsLoading(true);
            return await apiCreateFoodBooking(data, bookingId);
        } finally {
            setIsLoading(false);
        }
    }

    const fetchCancelBooking = async () => {
        try {
            setIsLoading(true);
            return await apiCancelBooking();
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        bookingDetail,
        fetchBookingDetail,
        createNewBooking,
        createNewFoodBooking,
        fetchCancelBooking
    };
};

export const useMyBookings = () => {
    const [bookings, setBookings] = useState<MyBookingResponse[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [totalCount, setTotalCount] = useState<number | null>(null);

    const fetchMyBookings = async () => {
        setIsLoading(true);
        const data = await apiGetMyBookings();
        if (data) {
            setBookings(data)
            setTotalCount(data.length);
        };
        setIsLoading(false);
    };

    return { bookings, totalCount, isLoading, fetchMyBookings };
};

export const useCountdown = () => {
    const [remainingSeconds, setRemainingSeconds] = useState<number | null>(null);

    useEffect(() => {
        const expiryTimeStr = localStorage.getItem("confirmExpiryTime");
        if (!expiryTimeStr) return;

        const expiry = new Date(expiryTimeStr).getTime();
        let timer: ReturnType<typeof setInterval>; // Khai báo trước

        const update = () => {
            const now = Date.now();
            const diff = Math.max(Math.floor((expiry - now) / 1000), 0);
            setRemainingSeconds(diff);

            if (diff <= 0) {
                clearInterval(timer);
                localStorage.removeItem("confirmExpiryTime");
            }
        };

        update(); // initial run
        timer = setInterval(update, 1000); // Gán sau khi khai báo

        return () => clearInterval(timer);
    }, []);

    return { remainingSeconds };
};


export const useLastestBooking = () => {
    const [booking, setBooking] = useState<BookingDetailLastestResponse | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(false);

    const fetchLastestBooking = async () => {
        setIsLoading(true);
        const data = await apiGetLastestBooking();
        if (data) {
            setBooking(data)
        };
        setIsLoading(false);
    };

    return { booking, isLoading, fetchLastestBooking };
};

export const useBookingQRCode = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [qrCode, setQrCode] = useState<BookingQRCodeResponse | null>(null);
    const [error, setError] = useState<string | null>(null);

    const fetchBookingQRCode = async (bookingId: string, mode: 'link' | 'data' = 'link') => {
        setIsLoading(true);
        setError(null);
        try {
            const blob = await apiGetBookingQRCode(bookingId, mode);
            setQrCode(blob);
            return blob;
        } catch (e: any) {
            setError(e.message || 'Lỗi khi lấy QR code');
            return null;
        } finally {
            setIsLoading(false);
        }
    };
    return { isLoading, qrCode, error, fetchBookingQRCode };
};

export const useVerifyBooking = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [result, setResult] = useState<VerifyBookingResponse | null>(null);
    const [error, setError] = useState<string | null>(null);
    const fetchVerifyBooking = async (bookingId: string) => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiVerifyBookingByLink(bookingId);
            setResult(res);
            return res;
        } catch (e: any) {
            setError(e.message || 'Lỗi xác thực booking');
            return null;
        } finally {
            setIsLoading(false);
        }
    };
    return { isLoading, result, error, fetchVerifyBooking };
};

export const useScanBooking = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [result, setResult] = useState<ScanBookingResponse | null>(null);
    const [error, setError] = useState<string | null>(null);
    const fetchScanBooking = async (bookingId: string) => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiScanBooking(bookingId);
            setResult(res);
            return res;
        } catch (e: any) {
            setError(e.message || 'Lỗi scan booking');
            return null;
        } finally {
            setIsLoading(false);
        }
    };
    return { isLoading, result, error, fetchScanBooking };
};

export const useApplicablePromotions = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [promotions, setPromotions] = useState<PromotionResponse[] | null>(null);
    const [error, setError] = useState<string | null>(null);
    const fetchApplicablePromotions = async (userId?: string) => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiGetApplicablePromotions(userId);
            setPromotions(res);
            return res;
        } catch (e: any) {
            setError(e.message || 'Lỗi lấy promotion áp dụng');
            return null;
        } finally {
            setIsLoading(false);
        }
    };
    return { isLoading, promotions, error, fetchApplicablePromotions };
};

export const useCleanupExpiredBookings = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [success, setSuccess] = useState<boolean | null>(null);
    const [error, setError] = useState<string | null>(null);
    const cleanupExpiredBookings = async () => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiCleanupExpiredBookings();
            setSuccess(res);
            return res;
        } catch (e: any) {
            setError(e.message || 'Lỗi cleanup expired bookings');
            return false;
        } finally {
            setIsLoading(false);
        }
    };
    return { isLoading, success, error, cleanupExpiredBookings };
};