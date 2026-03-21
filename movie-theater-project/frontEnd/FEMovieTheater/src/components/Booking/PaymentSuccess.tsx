import React, { useEffect, useState } from "react";
import {
  CheckCircle,
  Ticket,
  CreditCard,
  Download,
  Share2,
  Home,
  History,
} from "lucide-react";
import styles from "./module-css/PaymentSuccess.module.css";
import { BookingDetailLastestResponse } from "../../interfaces/modules/booking.ts";
import { useNavigate } from "react-router-dom";
import { Result } from "antd";
import { MovieDetailBar } from "./InfoBar/MovieInfoBar.tsx";
import { SeatInfoBar } from "./InfoBar/SeatInfoBar.tsx";
import { FoodInfoBar } from "./InfoBar/FoodInfoBar.tsx";
import axiosInstance from "../../utils/modules/axiosInstance.ts";

interface PaymentSuccessProps {
  booking: BookingDetailLastestResponse;
  onViewHistory: () => void;
  onShareTicket?: () => void;
}

const PaymentSuccess: React.FC<PaymentSuccessProps> = ({
  booking,
  onViewHistory,
  onShareTicket,
}) => {
  const navigate = useNavigate();
  const [qrUrl, setQrUrl] = useState<string | null>(null);
  useEffect(() => {

    axiosInstance
    .get(`/api/booking/generate-qr/${booking.bookingId}`, {
      responseType: "blob",
    })
    .then((res: any) => {
      const url = URL.createObjectURL(res.data);
      setQrUrl(url);
    })
    .catch(() => setQrUrl(null));
  }, []);
  
  const formatCurrency = (amount: number) =>
    new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(amount);

  const formatDateTime = (dateString?: string) => {
    if (!dateString) return { date: "", time: "" };
    const date = new Date(dateString);
    return {
      date: date.toLocaleDateString("vi-VN"),
      time: date.toLocaleTimeString("vi-VN", {
        hour: "2-digit",
        minute: "2-digit",
        hour12: false,
      }),
    };
  };

  const getPaymentMethodIcon = (method: string) => {
    switch (method) {
      case "VIETQR":
        return "🏦";
      case "VNPay":
        return "💳";
      case "Momo":
        return "📱";
      case "Cash":
        return "💵";
      default:
        return "💳";
    }
  };

  // Format movie & paid times
  const movieDateTime = formatDateTime(booking.movieInfo?.startTime);
  const paidDateTime = formatDateTime(booking.paidDate);

  const handleDownloadQr = () => {
    if (qrUrl) {
      const link = document.createElement("a");
      link.href = qrUrl;
      // đặt tên file theo bookingId
      link.download = `qr_${booking.bookingId}.png`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    }
  };
    

  return (
    <div className={styles.container}>
      <div className={styles.content}>
        <Result
          status="success"
          title="Payment Successfully!"
          subTitle={`Order Number: ${booking.bookingId}`}
        />

        <div className={styles.mainGrid}>
          {/* Left Column */}
          <div className={styles.leftColumn}>
            {/* Movie Information */}
            {booking.movieInfo?.startTime && (
              <MovieDetailBar
                movieTitle={booking.movieInfo.movieTitle}
                date={movieDateTime.date}
                time={movieDateTime.time}
                roomName={booking.movieInfo.roomName}
              />
            )}

            {/* Tickets */}
            {booking.tickets?.length > 0 && booking.movieInfo && (
              <SeatInfoBar seats={booking.tickets} />
            )}

            {/* Food */}
            {(booking.foodItems?.length > 0 ||
              booking.foodCombos?.length > 0) && (
              <FoodInfoBar
                foodCombos={booking.foodCombos || []}
                foodItems={booking.foodItems || []}
              />
            )}
          </div>

          {/* Right Column */}
          <div className={styles.rightColumn}>
            {/* Payment Information */}
            <div className={styles.card}>
              <div className={styles.cardHeader}>
                <CreditCard size={20} />
                <h3>Thông Tin Thanh Toán</h3>
              </div>
              <div className={styles.paymentInfo}>
                <div className={styles.paymentDetail}>
                  <span>Phương thức:</span>
                  <div className={styles.paymentMethod}>
                    <span>
                      {getPaymentMethodIcon(booking.transaction.paymentMethod)}
                    </span>
                    <span>{booking.transaction.paymentMethod}</span>
                  </div>
                </div>
                <div className={styles.paymentDetail}>
                  <span>Mã giao dịch:</span>
                  <span>#{booking.transaction.transactionId}</span>
                </div>
                <div className={styles.paymentDetail}>
                  <span>Thời gian thanh toán:</span>
                  <span>
                    {paidDateTime.date} {paidDateTime.time}
                  </span>
                </div>
                <div className={styles.paymentDetail}>
                  <span>Trạng thái:</span>
                  <span className={styles.statusPaid}>Đã thanh toán</span>
                </div>
              </div>
            </div>

            {/* Price Breakdown */}
            <div className={styles.card}>
              <div className={styles.cardHeader}>
                <CheckCircle size={20} />
                <h3>Chi Tiết Giá</h3>
              </div>
              <div className={styles.priceBreakdown}>
                {/* Subtotal: có thể do vé, đồ ăn, combo */}
                <div className={styles.priceRow}>
                  <span>Tạm tính:</span>
                  <span>{formatCurrency(booking.subtotal)}</span>
                </div>

                {/* Promotion */}
                {booking.promotion && (
                  <div className={`${styles.priceRow} ${styles.discount}`}>
                    <span>{booking.promotion.name}:</span>
                    <span>-{booking.promotion.discount}%</span>
                  </div>
                )}

                <div className={`${styles.priceRow} ${styles.total}`}>
                  <span>Tổng cộng:</span>
                  <span>{formatCurrency(booking.totalPrice)}</span>
                </div>
              </div>
            </div>

            {/* QR Code / Ticket Actions */}
            {(booking.tickets?.length > 0 ||
              onShareTicket) && (
              <div className={styles.card}>
                <div className={styles.cardHeader}>
                  <Ticket size={20} />
                  <h3>Vé Điện Tử</h3>
                </div>
                <div className={styles.ticketActions}>
                  <div className={styles.qrPlaceholder}>
                    <div className={styles.qrCode}>
                      {qrUrl && <>
                        <img
                          src={qrUrl}
                          alt="QR code booking"
                          style={{ width: 140, height: 140, objectFit: "contain" }}
                        />
                      </>}
                    </div>
                  </div>
                  <div className={styles.actionButtons}>
                    {handleDownloadQr && (
                      <button
                        className={styles.actionButton}
                        onClick={handleDownloadQr}
                      >
                        <Download size={16} />
                        Tải vé
                      </button>
                    )}
                    {onShareTicket && (
                      <button
                        className={styles.actionButton}
                        onClick={onShareTicket}
                      >
                        <Share2 size={16} />
                        Chia sẻ
                      </button>
                    )}
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Bottom Actions */}
        <div className={styles.bottomActions}>
          <button
            className={styles.secondaryButton}
            onClick={() => navigate("/")}
          >
            <Home size={16} />
            Về trang chủ
          </button>
          <button className={styles.primaryButton} onClick={onViewHistory}>
            <History size={16} />
            Xem lịch sử đặt vé
          </button>
        </div>
      </div>
    </div>
  );
};

export default PaymentSuccess;
