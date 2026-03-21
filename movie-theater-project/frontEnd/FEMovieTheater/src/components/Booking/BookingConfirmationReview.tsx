import React, { useEffect, useState } from "react";
import { ArrowLeft, CheckCircle, Clock, Loader2, Ticket } from "lucide-react";
import styles from "./module-css/BookingConfirmation.module.css";
import { BookingDetailResponse } from "../../interfaces/modules/booking.ts";
import AvailablePromotion from "./AvailablePromotion.tsx";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import { useUserDetail } from "../../hooks/modules/useUser.ts";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { UserInfoResponse } from "../../interfaces/modules/user.ts";
import { CouponResponse } from "../../interfaces/modules/coupon.ts";
import { CurrentCustomer, UserInfo } from "./UserInfo.tsx";
import PriceBreakdown from "./TotalPrice.tsx";
import AutoLayout from "../../layouts/Layout.tsx";
import PaymentMethod from "./PaymentMenthod.tsx";
import { MovieDetailBar } from "./InfoBar/MovieInfoBar.tsx";
import { SeatInfoBar } from "./InfoBar/SeatInfoBar.tsx";
import { FoodInfoBar } from "./InfoBar/FoodInfoBar.tsx";
import PointExchange from "./PointExchange.tsx";
import {
  apiGetLoyaltyInfoByMe,
  apiGetLoyaltyInfoByUserId,
} from "../../apis/modules/apiLoyalty.ts";
import { Input, message } from "antd";

interface BookingConfirmationReviewProps {
  bookingData: BookingDetailResponse;
  promotionData: PromotionResponse[];
  onConfirm: () => Promise<void>;
  onCancel: () => void;
  selectedPromotion: PromotionResponse | null;
  setSelectedPromotion: (promotion: PromotionResponse | null) => void;
  selectedCoupon: CouponResponse | null;
  setSelectedCoupon: (coupon: CouponResponse | null) => void;
  timeLeft?: number | null;
  setSelectedPhone: (phone: string | null) => void;
  selectedPayment?: string | null;
  setSelectedPayment?: (payment: string | null) => void;
  isConfirming?: boolean;
  setIsConfirming: (isConfirming: boolean) => void;
  selectedPoint: number;
  setSelectedPoint: (point: number) => void;
  setUseAllPoint: (use: boolean) => void;
  cashAmount: number | null | undefined;
  setCashAmount: (mn: number) => void;
  setIsCashEnough: (e: boolean) => void;
  setSelectedUserId: (u: string | null) => void;
}

const BookingConfirmationReview: React.FC<BookingConfirmationReviewProps> = ({
  bookingData,
  onConfirm,
  onCancel,
  promotionData,
  selectedPromotion,
  setSelectedPromotion,
  selectedCoupon,
  setSelectedCoupon,
  timeLeft,
  setSelectedPhone,
  selectedPayment,
  setSelectedPayment,
  isConfirming,
  selectedPoint,
  setSelectedPoint,
  setUseAllPoint,
  cashAmount,
  setCashAmount,
  setIsCashEnough,
  setSelectedUserId,
}) => {
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  // const {userProfile, fetchUserInfo} = useUserDetail();
  const { user } = useAuthContext();
  const { userDetail, fetchUserInfoByPhone } = useUserDetail();
  const [maxPoint, setMaxPoint] = useState<number>(0);
  const [rankDiscount, setRankDiscount] = useState<number>(0);
  const [checkedUser, setCheckedUser] = useState<UserInfoResponse | null>(null);
  const [phone, setPhone] = useState("");
  const [total, setTotal] = useState(0);
  const [changeAmount, setChangeAmount] = useState<number | undefined>();
  const [finalTotal, setFinalPrice] = useState<number | null>();

  const handleCheckPhone = async () => {
    if (!phone.trim()) {
      message.warning("Vui lòng nhập số điện thoại.");
      setCheckedUser(null);
      setSelectedPhone(null);
      setSelectedUserId(null);
      return;
    }
    await fetchUserInfoByPhone(phone.trim());
  };

  useEffect(() => {
    if (!userDetail) return;
    setCheckedUser(userDetail);
    setSelectedPhone(phone);
    setSelectedUserId(userDetail.userId);
    getMemberLoyalty().then();
  }, [userDetail]);

  const getMemberLoyalty = async () => {
    if (user?.roles.includes("ROLE_MEMBER")) {
      const response = await apiGetLoyaltyInfoByMe();
      if (response) {
        setMaxPoint(response.currentPoints);
        setRankDiscount(response.currentTierDiscount || 0);
      }
    } else if (userDetail) {
      const response = await apiGetLoyaltyInfoByUserId(userDetail.userId);
      if (response) {
        setMaxPoint(response.currentPoints);
        setRankDiscount(response.currentTierDiscount || 0);
      }
    }
  };

  useEffect(() => {
    getMemberLoyalty().then();
  }, []);

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(Math.abs(amount)); // loại bỏ dấu âm
  };

  const formatTime = (seconds: number) => {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes}:${remainingSeconds.toString().padStart(2, "0")}`;
  };

  useEffect(() => {
    if (cashAmount && finalTotal) {
      setChangeAmount(cashAmount - finalTotal);
      setIsCashEnough(cashAmount - finalTotal >= 0);
    }

  }, [finalTotal, cashAmount])

  return (
    <AutoLayout
      child={
        <div
          className={styles.container}
          style={
            user?.roles.includes("ROLE_EMPLOYEE") ? { background: "none" } : {}
          }
        >
          <div style={{ width: "70%" }}>
            <div className={styles.header}>
              <div className={styles.headerGradient}>
                <h1 className={styles.title}>Xác Nhận Đặt Vé</h1>
                <p className={styles.subtitle}>
                  Vui lòng kiểm tra lại thông tin đặt vé của bạn
                </p>

                <div className={styles.timeAndId}>
                  <div className={styles.timeLeft}>
                    <Clock size={16} />
                    {timeLeft && (
                      <span>Thời gian giữ ghế: {formatTime(timeLeft)}</span>
                    )}
                  </div>
                  <div className={styles.bookingId}>
                    <Ticket size={16} />
                    <span>Mã đặt vé: {bookingData.bookingId}</span>
                  </div>
                </div>
              </div>
            </div>

            <div style={{ display: "flex", gap: "20px" }}>
              <div className={styles.leftColumn}>
                <MovieDetailBar
                  movieTitle={bookingData.movieName}
                  date={bookingData.date}
                  time={bookingData.time}
                  roomName={bookingData.screen}
                />

                <UserInfo
                  isEmployee={user?.roles.includes("ROLE_EMPLOYEE")}
                  phoneInput={phone}
                  setPhoneInput={setPhone}
                  handlePhoneCheck={handleCheckPhone}
                />

                {user?.roles.includes("ROLE_MEMBER") ? (
                  <CurrentCustomer
                    fullName={user?.fullName}
                    email={user?.email}
                  />
                ) : checkedUser ? (
                  <CurrentCustomer
                    fullName={checkedUser.fullName}
                    email={checkedUser.email}
                  />
                ) : null}

                <AvailablePromotion
                  promotions={promotionData}
                  setSelectedPromotion={setSelectedPromotion}
                  setSelectedCoupon={setSelectedCoupon}
                />

                {((userDetail && user?.roles.includes("ROLE_EMPLOYEE")) ||
                  user?.roles.includes("ROLE_MEMBER")) &&
                  maxPoint > 0 && (
                    <PointExchange
                      selectedPoint={selectedPoint}
                      setSelectedPoint={setSelectedPoint}
                      maxPoint={maxPoint}
                      totalPrice={total}
                      selectedPromotion={selectedPromotion}
                      setUseAllPoint={setUseAllPoint}
                      rankDiscount={rankDiscount}
                    />
                  )}

                <PaymentMethod
                  payments={[
                    {
                      payment: "VNPay",
                      title: "Chuyển khoản ngân hàng",
                      description: "Không mất phí",
                    },
                    ...(user?.roles.includes("ROLE_EMPLOYEE")
                      ? [
                          {
                            payment: "Cash",
                            title: "Thanh toán tiền mặt",
                            description: "Chỉ dành cho nhân viên",
                          },
                        ]
                      : []),
                  ]}
                  selectedPayment={selectedPayment}
                  setSelectedPayment={setSelectedPayment}
                />
                {user?.roles.includes("ROLE_EMPLOYEE") && finalTotal &&
                  selectedPayment === "Cash" && (
                    <div style={{ margin: "16px 0" }}>
                      <label>Số tiền khách đưa: </label>
                      <Input
                        type="number"
                        min={total}
                        value={cashAmount || 0}
                        onChange={(e) => {
                          setCashAmount(Number(e.target.value));
                        }}
                        placeholder={`Tối thiểu ${formatCurrency(total)}`}
                        style={{ width: 200 }}
                      />
                      {changeAmount !== undefined && changeAmount >= 0 && (
                        <div style={{ marginTop: 8 }}>
                          <strong>
                            Tiền thối lại: {formatCurrency(changeAmount)}
                          </strong>
                        </div>
                      )}
                    </div>
                  )}
              </div>

              <div className={styles.rightColumn}>
                <SeatInfoBar seats={bookingData.seats} />

                <FoodInfoBar
                  foodItems={bookingData.foodItems}
                  foodCombos={bookingData.foodCombos}
                />

                <PriceBreakdown
                  seats={bookingData.seats}
                  foodItems={bookingData.foodItems}
                  foodCombos={bookingData.foodCombos}
                  selectedPromotion={selectedPromotion}
                  selectedCoupon={selectedCoupon}
                  formatCurrency={formatCurrency}
                  setTotal={setTotal}
                  selectPoint={selectedPoint}
                  rankDiscount={rankDiscount}
                  setFinalPrice={setFinalPrice}
                />
              </div>
            </div>

            <div className={styles.actions} style={{ marginTop: "20px" }}>
              <button
                className={styles.cancelButton}
                onClick={onCancel}
                disabled={isConfirming}
              >
                <ArrowLeft size={16} />
                Quay lại
              </button>

              <button
                className={styles.confirmButton}
                onClick={() => setShowConfirmModal(true)}
                disabled={isConfirming}
              >
                {isConfirming ? (
                  <>
                    <Loader2 size={16} className={styles.spinning} />
                    Đang xử lý...
                  </>
                ) : (
                  <>
                    <CheckCircle size={16} />
                    Xác nhận đặt vé
                  </>
                )}
              </button>
            </div>
          </div>

          {showConfirmModal && finalTotal && (
            <div
              className={styles.modalOverlay}
              onClick={() => setShowConfirmModal(false)}
            >
              <div
                className={styles.modal}
                onClick={(e) => e.stopPropagation()}
              >
                <div className={styles.modalHeader}>
                  <h3>Xác nhận đặt vé</h3>
                </div>
                <div className={styles.modalContent}>
                  <p>Bạn có chắc chắn muốn đặt vé với thông tin trên không?</p>
                  <p className={styles.modalTotal}>
                    <strong>Tổng tiền: {formatCurrency(finalTotal)}</strong>
                  </p>
                  <p className={styles.modalNote}>
                    Sau khi xác nhận, bạn sẽ không thể thay đổi thông tin đặt
                    vé.
                  </p>
                </div>
                <div className={styles.modalActions}>
                  <button
                    className={styles.modalCancel}
                    onClick={() => setShowConfirmModal(false)}
                  >
                    Hủy
                  </button>
                  <button
                    className={styles.modalConfirm}
                    onClick={onConfirm}
                    disabled={isConfirming}
                  >
                    {isConfirming ? (
                      <>
                        <Loader2 size={16} className={styles.spinning} />
                        Đang xử lý...
                      </>
                    ) : (
                      "Xác nhận thanh toán"
                    )}
                  </button>
                </div>
              </div>
            </div>
          )}
        </div>
      }
    />
  );
};

export default BookingConfirmationReview;
