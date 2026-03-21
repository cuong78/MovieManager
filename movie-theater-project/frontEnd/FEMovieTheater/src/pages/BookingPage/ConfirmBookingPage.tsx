// BookingDetailPage.tsx
import React, { useEffect, useState, useRef } from "react";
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
  apiCreateVietQrPayment,
  apiCheckPaymentStatus,
  apiProcessCashPayment,
} from "../../apis/modules/apiPayment.ts";
import { Modal } from "antd";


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

  const [cashAmount, setCashAmount] = useState<number | null>();
  const [isCashEnough, setIsCashEnough] = useState<boolean>(false);

  // VietQR state
  const [qrModalVisible, setQrModalVisible] = useState(false);
  const [qrData, setQrData] = useState<any>(null);
  const pollingRef = useRef<ReturnType<typeof setInterval> | null>(null);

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

  // Cleanup polling on unmount
  useEffect(() => {
    return () => {
      if (pollingRef.current) {
        clearInterval(pollingRef.current);
      }
    };
  }, []);

  const startPaymentPolling = () => {
    if (pollingRef.current) clearInterval(pollingRef.current);

    pollingRef.current = setInterval(async () => {
      try {
        const status = await apiCheckPaymentStatus();
        if (status?.status === "PAID") {
          if (pollingRef.current) clearInterval(pollingRef.current);
          setQrModalVisible(false);
          toast.success("Thanh toán thành công!");
          navigate("/booking-result-detail");
        } else if (status?.status === "EXPIRED" || status?.status === "NONE") {
          if (pollingRef.current) clearInterval(pollingRef.current);
          setQrModalVisible(false);
          toast.error("Hết thời gian thanh toán!");
          navigate(`/booking/select-seat/${movieId}/${showtimeId}`);
        }
      } catch (e) {
        console.error("Polling error:", e);
      }
    }, 3000); // Poll every 3 seconds
  };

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

    if (ok && selectedPayment === "Cash" && cashAmount) {
      const result = await apiProcessCashPayment(cashAmount);
      if (result) {
        toast.success("Thanh toán thành công!");
        navigate("/employee/booking-result-detail");
      }
    }

    if (ok && selectedPayment === "VNPay") {
      // VietQR flow: generate QR code and show modal
      try {
        const result = await apiCreateVietQrPayment();
        if (result) {
          setQrData(result);
          setQrModalVisible(true);
          startPaymentPolling();
        }
      } catch (e) {
        toast.error("Không thể tạo mã QR thanh toán!");
        setIsConfirming(false);
      }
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

  const handleCloseQrModal = () => {
    if (pollingRef.current) clearInterval(pollingRef.current);
    setQrModalVisible(false);
  };

  useEffect(() => {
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
          setUseAllPoint={() => {}}
          cashAmount={cashAmount}
          setCashAmount={setCashAmount}
          setIsCashEnough={setIsCashEnough}
          setSelectedUserId={setSelectedUserId}
        />
      ) : (
        <LoadingComponent type={"Component"} />
      )}

      {/* VietQR Payment Modal */}
      <Modal
        title="Quét mã QR để thanh toán"
        open={qrModalVisible}
        onCancel={handleCloseQrModal}
        footer={null}
        centered
        width={450}
      >
        <div style={{ textAlign: "center", padding: "20px" }}>
          {(() => {
            // VietQR response: qrData is the raw API response map
            const qr = qrData?.qrData;
            const imgUrl = qr?.qrDataURL || qr?.qrCode || qr?.data?.qrDataURL || qr?.data?.qrCode;
            
            if (!imgUrl && qr) {
              console.log("VietQR qrData keys:", Object.keys(qr));
              console.log("VietQR full qrData:", JSON.stringify(qr, null, 2));
            }

            if (imgUrl && imgUrl.startsWith("http")) {
              return <img src={imgUrl} alt="VietQR Payment" style={{ maxWidth: "350px", margin: "0 auto" }} />;
            } else if (imgUrl) {
              return <img src={`data:image/png;base64,${imgUrl}`} alt="VietQR Payment" style={{ maxWidth: "350px", margin: "0 auto" }} />;
            } else {
              return <p>Đang tạo mã QR... (check console for response)</p>;
            }
          })()}
          <div style={{ marginTop: 16 }}>
            <p style={{ fontSize: 18, fontWeight: "bold", color: "#1890ff" }}>
              Số tiền:{" "}
              {qrData?.totalPrice?.toLocaleString("vi-VN")} VNĐ
            </p>
            <p style={{ color: "#888" }}>
              Mở app ngân hàng và quét mã QR để thanh toán
            </p>
            <p style={{ color: "#ff4d4f", fontSize: 13 }}>
              ⏳ Thanh toán sẽ tự động được xác nhận sau khi chuyển khoản thành
              công
            </p>
          </div>
        </div>
      </Modal>
    </>
  );
};

export default ConfirmBookingPage;
