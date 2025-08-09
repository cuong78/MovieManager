// BookingDetailPage.tsx
import React, { useEffect, useState } from "react";
import BookingConfirmationReview from "../../components/Booking/BookingConfirmationReview.tsx";
import { useBooking, useCountdown } from "../../hooks/modules/useBooking.ts";
import { LoadingComponent } from "../../components/common/Loading.tsx";
import { useApplicablePromotions } from "../../hooks/modules/useBooking.ts";
import { apiConfirmBooking } from "../../apis/modules/apiBooking.ts";
import { useNavigate, useParams } from "react-router-dom";
import { toast } from "react-toastify";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import { CouponResponse } from "../../interfaces/modules/coupon.ts";
import {
  apiCreateVNPayUrl,
  apiProcessCashPayment,
} from "../../apis/modules/apiPayment.ts";

const ConfirmBookingPage: React.FC = () => {
  const { bookingDetail, fetchBookingDetail } = useBooking();
  const { promotions, fetchApplicablePromotions } = useApplicablePromotions();
  const [selectedPromotion, setSelectedPromotion] =
    useState<PromotionResponse | null>(null);
  const [selectedCoupon, setSelectedCoupon] = useState<CouponResponse | null>(
    null
  );
  const [selectedPhone, setSelectedPhone] = useState<string | null>(null);
  const [selectedUserId, setSelectedUserId] = useState<string | null>(null);
  const [selectedPayment, setSelectedPayment] = useState<string | null>(null);
  const [selectedPoint, setSelectedPoint] = useState<number>(0);
  const navigate = useNavigate();
  const { remainingSeconds } = useCountdown();
  const { movieId, showtimeId } = useParams<{
    movieId: string;
    showtimeId: string;
  }>();
  const { fetchCancelBooking } = useBooking();
  const [isConfirming, setIsConfirming] = useState(false);
  const [useAllPoint, setUseAllPoint] = useState<boolean>(false);
  const [cashAmount, setCashAmount] = useState<number | null>();
  const [isCashEnough, setIsCashEnough] = useState<boolean>(false);

  useEffect(() => {
    fetchBookingDetail().then();
    fetchApplicablePromotions().then();
  }, []);

  useEffect(() => {
    if (selectedUserId) {
      fetchApplicablePromotions(selectedUserId).then();
    } else {
      fetchApplicablePromotions().then();
    }
  }, [selectedUserId]);

  const handleConfirmBooking = async () => {
    if (!selectedPayment) {
      toast.error("Vui lòng chọn phương thức thanh toán!");
      setIsConfirming(false);
      return;
    }

    const promoId = selectedPromotion?.promotionId ?? null;
    const couponCode = promoId ? null : selectedCoupon?.code;
    const usePoint = selectedPoint !== 0 ? selectedPoint : null;

    if (selectedPayment === "Cash" && !isCashEnough) {
      toast.error("Không đủ tiền để thanh toán!");
      setIsConfirming(false);
      return;
    }

    const ok = await apiConfirmBooking(
      selectedPhone,
      promoId,
      couponCode,
      usePoint
    );

    // if (useAllPoint && ok) {
    //   navigate("/booking-result-detail");
    // }

    if (ok && selectedPayment === "Cash" && cashAmount) {
      const result = await apiProcessCashPayment(cashAmount);
      if (result) {
        toast.success("Thanh toán thành công!");
        navigate("/employee/booking-result-detail");
      }
    }

    if (ok && selectedPayment === "VNPay") {
      const result = await apiCreateVNPayUrl();
      if (result) window.location.href = result;
    }
  };

  const handleCancelBooking = async () => {
    toast.success("Quay lại trang chọn ghế");
    await fetchCancelBooking();
    navigate(`/booking/select-seat/${movieId}/${showtimeId}`);
  };

  const handleBackToSelectSeat = async () => {
    await fetchCancelBooking();
    navigate(`/booking/select-seat/${movieId}/${showtimeId}`);
  };

  useEffect(() => {
    // console.log('Remaining seconds:', remainingSeconds);
    if (remainingSeconds === 0) {
      toast.warning("Hết thời gian đặt vé!");
      handleBackToSelectSeat().then();
    }
  }, [remainingSeconds]);

  return (
    <>
      {bookingDetail && promotions ? (
        <BookingConfirmationReview
          bookingData={bookingDetail}
          promotionData={promotions}
          onConfirm={handleConfirmBooking}
          onCancel={handleCancelBooking}
          selectedPromotion={selectedPromotion}
          setSelectedPromotion={setSelectedPromotion}
          selectedCoupon={selectedCoupon}
          setSelectedCoupon={setSelectedCoupon}
          timeLeft={remainingSeconds}
          setSelectedPhone={setSelectedPhone}
          setSelectedPayment={setSelectedPayment}
          selectedPayment={selectedPayment}
          isConfirming={isConfirming}
          setIsConfirming={setIsConfirming}
          selectedPoint={selectedPoint}
          setSelectedPoint={setSelectedPoint}
          setUseAllPoint={setUseAllPoint}
          cashAmount={cashAmount}
          setCashAmount={setCashAmount}
          setIsCashEnough={setIsCashEnough}
          setSelectedUserId={setSelectedUserId}
        />
      ) : (
        <LoadingComponent type={"Component"} />
      )}
    </>
  );
};

export default ConfirmBookingPage;
