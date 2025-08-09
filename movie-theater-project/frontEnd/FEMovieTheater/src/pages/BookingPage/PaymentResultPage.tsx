import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import {useAuthContext} from "../../context/AuthContext.tsx";
import {useLastestBooking} from "../../hooks/modules/useBooking.ts";
import {LoadingComponent} from "../../components/common/Loading.tsx";
import AutoLayout from "../../layouts/Layout.tsx";
import PaymentSuccess from "../../components/Booking/PaymentSuccess.tsx";

const PaymentResultPage = () => {
    const navigate = useNavigate();
    const {user} = useAuthContext();
    const { fetchLastestBooking, booking, isLoading} = useLastestBooking();

    useEffect(() => {
        fetchLastestBooking().then();
    }, []);

    const handleViewHistory = () => {
        if (user?.roles.includes('ROLE_EMPLOYEE')) {
            navigate("/employee/bookings");
        } else {
            navigate("/booking-history");
        }
    };

    const handleShareTicket = () => {
        // Implement ticket sharing functionality
        if (navigator.share && booking) {
            navigator.share({
                title: `Vé xem phim ${booking.movieInfo.movieTitle}`,
                text: `Mã đặt vé: ${booking.bookingId}`,
                url: window.location.href
            }).catch(() => {
                // Fallback to copy to clipboard
                navigator.clipboard.writeText(
                    `Vé xem phim ${booking.movieInfo.movieTitle}\nMã đặt vé: ${booking.bookingId}`
                );
                toast.success("Đã sao chép thông tin vé!");
            });
        } else {
            // Fallback for browsers that don't support Web Share API
            if (booking) {
                navigator.clipboard.writeText(
                    `Vé xem phim ${booking.movieInfo.movieTitle}\nMã đặt vé: ${booking.bookingId}`
                );
                toast.success("Đã sao chép thông tin vé!");
            }
        }
    };

    return (
        <AutoLayout child={
            <>
                {!isLoading && booking ? (
                    <PaymentSuccess
                        booking={booking}
                        onViewHistory={handleViewHistory}
                        onShareTicket={handleShareTicket}
                    />
                ) : (
                    <LoadingComponent type={'Component'} />
                )}
            </>
        }/>
    );
};

export default PaymentResultPage;
