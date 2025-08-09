import React, { useEffect, useState } from "react";
import { useBooking, useCountdown } from "../../hooks/modules/useBooking.ts";
import EmployeeLayout from "../../layouts/EmployeeLayout/EmployeeLayout.tsx";
import styles from "../../components/Booking/module-css/BookingConfirmation.module.css";
import { ArrowLeft, CheckCircle, Clock, Loader2, Ticket } from "lucide-react";
import PaymentMethod from "../../components/Booking/PaymentMenthod.tsx";
import { Input } from "antd";
import { FoodInfoBar } from "../../components/Booking/InfoBar/FoodInfoBar.tsx";
import PriceBreakdown from "../../components/Booking/TotalPrice.tsx";
import { toast } from "react-toastify";
import { useNavigate } from "react-router-dom";
import { apiConfirmBooking } from "../../apis/modules/apiBooking.ts";

import {
  apiCreateVNPayUrl,
  apiProcessCashPayment,
} from "../../apis/modules/apiPayment.ts";

const ConfirmFoodOnlyBookingPage: React.FC = () => {
  const { bookingDetail, fetchBookingDetail, fetchCancelBooking } =
    useBooking();
  const { remainingSeconds } = useCountdown();
  const [selectedPayment, setSelectedPayment] = useState<string | null>(null);
  const [cashAmount, setCashAmount] = useState<number | null>();
  const [total, setTotal] = useState(0);
  const [changeAmount, setChangeAmount] = useState<number | undefined>();
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const navigate = useNavigate();
  const [isConfirming, setIsConfirming] = useState(false);

  useEffect(() => {
    fetchBookingDetail().then();
  }, []);

  useEffect(() => {
    if (cashAmount) {
      setChangeAmount(cashAmount - total);
    }
  }, [cashAmount, total]);

  const formatTime = (seconds: number) => {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes}:${remainingSeconds.toString().padStart(2, "0")}`;
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(Math.abs(amount));
  };

  const handleCancelBooking = async () => {
    toast.success("Quay lại trang chọn ghế");
    await fetchCancelBooking();
    navigate(`/employee`);
  };

  const handleConfirmBooking = async () => {
    if (!selectedPayment) {
      toast.error("Vui lòng chọn phương thức thanh toán!");
      setIsConfirming(false);
      return;
    }

    if (
      selectedPayment === "Cash" &&
      (cashAmount == null || cashAmount < total)
    ) {
      toast.error("Không đủ tiền để thanh toán!");
      setIsConfirming(false);
      return;
    }

    const ok = await apiConfirmBooking(null);

    if (ok && selectedPayment === "Cash" && cashAmount != null) {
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

  return (
    <EmployeeLayout
      children={
        <div className={styles.container} style={{ background: "none" }}>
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
                    {remainingSeconds && (
                      <span>
                        Thời gian giữ ghế: {formatTime(remainingSeconds)}
                      </span>
                    )}
                  </div>
                  <div className={styles.bookingId}>
                    <Ticket size={16} />
                    {bookingDetail && (
                      <span>Mã đặt vé: {bookingDetail.bookingId}</span>
                    )}
                  </div>
                </div>
              </div>
            </div>

            <div style={{ display: "flex", gap: "20px" }}>
              <div className={styles.leftColumn}>
                <PaymentMethod
                  payments={[
                    {
                      payment: "VNPay",
                      title: "Thanh toán VNPay",
                      description: "Không mất phí",
                    },
                    {
                      payment: "Cash",
                      title: "Thanh toán tiền mặt",
                      description: "Chỉ dành cho nhân viên",
                    },
                  ]}
                  selectedPayment={selectedPayment}
                  setSelectedPayment={setSelectedPayment}
                />
                {selectedPayment === "Cash" && (
                  <div style={{ margin: "16px 0" }}>
                    <label>Số tiền khách đưa: </label>
                    <Input
                      type="number"
                      min={total}
                      value={cashAmount || 0}
                      onChange={(e) => {
                        setCashAmount(Number(e.target.value));
                        setChangeAmount(Number(e.target.value) - total);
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
                {bookingDetail && (
                  <>
                    <FoodInfoBar
                      foodItems={bookingDetail.foodItems}
                      foodCombos={bookingDetail.foodCombos}
                    />

                    <PriceBreakdown
                      seats={[]}
                      foodItems={bookingDetail.foodItems}
                      foodCombos={bookingDetail.foodCombos}
                      formatCurrency={formatCurrency}
                      setTotal={setTotal}
                    />
                  </>
                )}
              </div>
            </div>

            <div className={styles.actions} style={{ marginTop: "20px" }}>
              <button
                className={styles.cancelButton}
                onClick={handleCancelBooking}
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

          {showConfirmModal && (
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
                    <strong>Tổng tiền: {formatCurrency(total)}</strong>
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
                    onClick={handleConfirmBooking}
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

export default ConfirmFoodOnlyBookingPage;
