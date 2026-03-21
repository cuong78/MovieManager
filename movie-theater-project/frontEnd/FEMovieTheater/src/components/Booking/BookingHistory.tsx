import React, { useEffect, useState } from "react";
import {
  Card,
  Tag,
  Button,
  Empty,
  Spin,
  Row,
  Col,
  Modal,
  Typography,
  Space,
  Rate,
  Pagination,
} from "antd";
import { CalendarOutlined, UserOutlined } from "@ant-design/icons";
import { useMyBookings } from "../../hooks/modules/useBooking.ts";
import { useMovieCRUD, useMovieList } from "../../hooks/modules/useMovie.ts";
import { useShowtimeDetailCRUD } from "../../hooks/modules/useShowtimeDetail.ts";
import { MyBookingResponse } from "../../interfaces/modules/booking.ts";
import styles from "./module-css/BookingHistory.module.css";
import { ComponentTitle } from "../common/Text.tsx";
import { MoviePoster } from "../Movie/Movie.tsx";
import { Sidebar } from "../Movie/Banner.tsx";
import { toast } from "react-toastify";
import TextArea from "antd/es/input/TextArea";
import { useNavigate } from "react-router-dom";

import { apiCreateFeedbackByBooking } from "../../apis/index.ts";
import axiosInstance from "../../utils/modules/axiosInstance.ts";
const { Title } = Typography;

export const BookingHistory: React.FC = () => {
  const { bookings, isLoading, fetchMyBookings } = useMyBookings();
  const { fetchUpcomingMovies, upComingMovies } = useMovieList();

  // pagination state
  const pageSize = 3;
  const [currentPage, setCurrentPage] = useState(1);

  // // maps for details
  // const [movieMap, setMovieMap] = useState<Record<number, MovieDetailResponse>>({});
  // const [showtimeMap, setShowtimeMap] = useState<Record<number, ShowTimeDetailResponse>>({});

  const [selectedBooking, setSelectedBooking] =
    useState<MyBookingResponse | null>(null);
  const [ratingModalVisible, setRatingModalVisible] = useState(false);
  const [rating, setRating] = useState<number>(0);
  const [comment, setComment] = useState<string>("");

  useEffect(() => {
    fetchMyBookings().then();
    fetchUpcomingMovies(0, 12).then();
  }, []);

  const startIndex = (currentPage - 1) * pageSize;
  const pagedBookings = bookings.slice(startIndex, startIndex + pageSize);

  const handleSubmit = async () => {
    if (rating === 0) return toast.error("Bạn cần đánh giá từ 1 đến 5 sao.");
    if (!selectedBooking)
      return toast.error("Không tìm thấy thông tin booking để đánh giá.");
    try {
      await apiCreateFeedbackByBooking(selectedBooking.bookingId, {
        rating,
        comment,
      });
      toast.success("Cảm ơn bạn đã đánh giá!");
      setRatingModalVisible(false);
      setRating(0);
      setComment("");
      await fetchMyBookings(); // Reload booking data after feedback
    } catch {
      toast.error("Gửi đánh giá thất bại, vui lòng thử lại.");
    }
  };

  const renderDetailModal = () => (
    <Modal
      open={ratingModalVisible}
      onCancel={() => setRatingModalVisible(false)}
      footer={null}
      title="Đánh giá phim"
    >
      {selectedBooking && (
        <Space direction="vertical" size="middle" style={{ width: "100%" }}>
          <div>
            <h3>Đánh giá của bạn:</h3>
            <Rate
              onChange={setRating}
              value={rating}
              style={{ fontSize: 24 }}
            />
          </div>
          <div>
            <h3>Nhận xét (tùy chọn):</h3>
            <TextArea
              rows={4}
              maxLength={300}
              value={comment}
              onChange={(e) => setComment(e.target.value)}
              placeholder="Viết nhận xét của bạn..."
            />
          </div>
          <Button type="primary" block size="large" onClick={handleSubmit}>
            Gửi đánh giá
          </Button>
        </Space>
      )}
    </Modal>
  );

  if (isLoading)
    return <Spin style={{ display: "block", margin: "40px auto" }} />;

  return (
    <>
      <ComponentTitle text="Booking History" />
      <div style={{ display: "flex", justifyContent: "center", marginTop: 20 }}>
        <div style={{ width: "30%" }} />
        <div style={{ width: "40%" }}>
          {pagedBookings.length === 0 ? (
            <Empty description="Không có lịch sử đặt vé" />
          ) : (
            <>
              {pagedBookings.map((booking) => (
                <BookingHistoryCard
                  setSelectedBooking={setSelectedBooking}
                  booking={booking}
                  setRatingModalVisible={setRatingModalVisible}
                />
              ))}
              <div
                style={{
                  width: "100%",
                  display: "flex",
                  justifyContent: "center",
                  marginTop: 20,
                }}
              >
                <Pagination
                  current={currentPage}
                  pageSize={pageSize}
                  total={bookings.length}
                  onChange={setCurrentPage}
                  style={{ textAlign: "center", marginTop: 24 }}
                />
              </div>
            </>
          )}
        </div>
        <div style={{ width: "30%", marginLeft: 20 }}>
          {/* sidebar left unchanged */}
          {upComingMovies && <Sidebar movies={upComingMovies} />}
        </div>
      </div>
      {renderDetailModal()}
    </>
  );
};

interface BookingCardProps {
  booking: MyBookingResponse;
  setSelectedBooking: (booking: MyBookingResponse | null) => void;
  setRatingModalVisible: (visible: boolean) => void;
}

export const BookingHistoryCard: React.FC<BookingCardProps> = ({
  booking,
  setSelectedBooking,
  setRatingModalVisible,
}) => {
  const { fetchShowtimeDetailById, showtimeDetail } = useShowtimeDetailCRUD();
  const { fetchMovieDetail, movieDetail } = useMovieCRUD();
  const getStatusColor = (status: string) =>
    ({
      PAID: "success",
      CONFIRMED: "processing",
      PENDING: "warning",
      EXPIRED: "default",
      CANCELLED: "error",
    }[status] || "default");
  const getStatusText = (status: string) =>
    ({
      PAID: "Đã thanh toán",
      CONFIRMED: "Đã xác nhận",
      PENDING: "Chờ xử lý",
      EXPIRED: "Đã hết hạn",
      CANCELLED: "Đã hủy",
    }[status] || status);
  const formatDate = (dateString: string) =>
    new Date(dateString).toLocaleString("vi-VN", {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  const formatCurrencyVND = (amount: number): string => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
      maximumFractionDigits: 0,
    }).format(amount);
  };

  const [qrUrl, setQrUrl] = useState<string | null>(null);
  useEffect(() => {
    fetchShowtimeDetailById(String(booking.showtimeDetailId)).then();
    fetchMovieDetail(String(booking.movieId)).then();
    // Nếu trạng thái là PAID thì fetch QR code
    if (booking.status === "PAID") {
      axiosInstance
        .get(`/api/booking/generate-qr/${booking.bookingId}`, {
          responseType: "blob",
        })
        .then((res: any) => {
          const url = URL.createObjectURL(res.data);
          setQrUrl(url);
        })
        .catch(() => setQrUrl(null));
    }
  }, []);
  const navigate = useNavigate();
  const handleContinue = async (selectedBooking: MyBookingResponse) => {
    if (selectedBooking.status === "PENDING") {
      navigate(
        `/booking/confirm/${selectedBooking.movieId}/${selectedBooking.showtimeDetailId}`
      );
    } else if (selectedBooking.status === "CONFIRMED") {
      // Navigate to confirm page for VietQR payment
      navigate(
        `/booking/confirm/${selectedBooking.movieId}/${selectedBooking.showtimeDetailId}`
      );
    }
  };

  return (
    <Card
      key={booking.bookingId}
      className={styles.bookingCard}
      style={{ marginBottom: 20 }}
    >
      <Row gutter={16} align="middle">
        <Col xs={24} sm={6}>
          {movieDetail && (
            <MoviePoster {...movieDetail} view="Detail" showBtn={false} />
          )}
        </Col>
        <Col xs={24} sm={12}>
          <Title level={5} className={styles.movieTitle}>
            {movieDetail?.title || "Phim"}
          </Title>
          <div className={styles.bookingMeta}>
            <div className={styles.metaItem}>
              <CalendarOutlined />
              <span>Ngày đặt: {formatDate(booking.bookingDate)}</span>
            </div>
            {showtimeDetail && (
              <>
                <div className={styles.metaItem}>
                  <span>Phòng chiếu: {showtimeDetail.roomName}</span>
                </div>
                <div className={styles.metaItem}>
                  <span>
                    Giờ chiếu:{" "}
                    {new Date(showtimeDetail.startTime).toLocaleTimeString([], {
                      hour: "2-digit",
                      minute: "2-digit",
                    })}
                  </span>
                </div>
              </>
            )}
            <div className={styles.metaItem}>
              <UserOutlined />
              <span>Ghế: {booking.seatNumbers.join(", ")}</span>
            </div>
          </div>
          {booking.status === "PAID" && (
            <Title level={5} className={styles.price}>
              Đã thanh toán: {formatCurrencyVND(booking.totalPrice)}
            </Title>
          )}
        </Col>
        <Col
          xs={24}
          sm={6}
          style={{
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            justifyContent: "center",
          }}
        >
          {/* QR code ngang với info */}
          {booking.status === "PAID" && qrUrl && (
            <div style={{ marginBottom: 12, textAlign: "center" }}>
              <img
                src={qrUrl}
                alt="QR code booking"
                style={{ width: 140, height: 140, objectFit: "contain" }}
              />
            </div>
          )}
          <Tag
            style={{ display: "flex", justifyContent: "center", marginTop: 8 }}
            color={getStatusColor(booking.status)}
            className={styles.statusTag}
          >
            {getStatusText(booking.status)}
          </Tag>
          {/* Chỉ hiện nút Rating khi trạng thái là USED */}
          {booking.status === "USED" ? (
            <div
              style={{
                marginTop: 8,
                display: "flex",
                justifyContent: "end",
              }}
            >
              <Button
                type="primary"
                onClick={() => {
                  setSelectedBooking(booking);
                  setRatingModalVisible(true);
                }}
              >
                Rating
              </Button>
            </div>
          ) : booking.status === "PENDING" ? (
            <div
              style={{
                marginTop: 8,
                display: "flex",
                justifyContent: "end",
              }}
            >
              <Button
                type="primary"
                onClick={() => {
                  handleContinue(booking);
                }}
              >
                Continue
              </Button>
            </div>
          ) : booking.status === "CONFIRMED" ? (
            <div
              style={{
                marginTop: 8,
                display: "flex",
                justifyContent: "end",
              }}
            >
              <Button
                type="primary"
                onClick={() => {
                  handleContinue(booking);
                }}
              >
                Continue
              </Button>
            </div>
          ) : null}
        </Col>
      </Row>
    </Card>
  );
};
