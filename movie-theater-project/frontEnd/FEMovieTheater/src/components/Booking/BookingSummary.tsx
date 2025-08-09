import React from "react";
import styles from "./module-css/BookingSummary.module.css";
import { SeatResponse } from "../../interfaces/modules/seat.ts";
import { ShowTimeDetailResponse } from "../../interfaces/modules/showtimeDetail.ts";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";
import { useBooking } from "../../hooks/modules/useBooking.ts";
import {
  BookingFoodsRequest,
  BookingSeatsRequest,
  BookingStatusResponse,
} from "../../interfaces/modules/booking.ts";
import { useAuthContext } from "../../context/AuthContext.tsx";
import {
  SelectedFoodCombos,
  SelectedFoodItems,
} from "../../interfaces/modules/food.ts";
import { Divider, Tag } from "antd";
import { apiCancelBooking } from "../../apis/modules/apiBooking.ts";

interface BookingSummaryProps {
  tabs: "Seat" | "Food";
  changeTab: (tabs: "Seat" | "Food") => void;
  selectedSeats: SeatResponse[];
  selectedFoodItems: SelectedFoodItems[];
  selectedFoodCombos: SelectedFoodCombos[];
  movieTitle: string;
  movieId: string;
  showtimeDetail: ShowTimeDetailResponse;
  onClearSelection: () => void;
}

export const BookingSummary: React.FC<BookingSummaryProps> = ({
  tabs,
  changeTab,
  selectedSeats,
  movieTitle,
  movieId,
  onClearSelection,
  showtimeDetail,
  selectedFoodItems,
  selectedFoodCombos,
}) => {
  const navigate = useNavigate();
  const totalSeatAmount = selectedSeats.reduce(
    (sum, seat) => sum + seat.price,
    0
  );
  const { createNewBooking, createNewFoodBooking } = useBooking();
  const { user } = useAuthContext();

  const handleBooking = async () => {
    if (selectedSeats.length === 0) {
      toast.warning("Please select at least one seat");
      return;
    }

    const data: BookingSeatsRequest = {
      showtimeDetailId: showtimeDetail.showtimeDetailId,
      seatIds: selectedSeats.map((seat) => seat.seatId),
    };

    try {
      let response: BookingStatusResponse | null = await createNewBooking(data);

      if (!response) {
        await apiCancelBooking().then(async () => {
          response = await createNewBooking(data);
        });
      }

      if (response) {
        const expiryTime = new Date(Date.now() + 2 * 60 * 1000);
        localStorage.setItem("confirmExpiryTime", expiryTime.toISOString());
        if (selectedFoodItems.length > 0 || selectedFoodCombos.length > 0) {
          const foodData: BookingFoodsRequest = {
            foodItems: selectedFoodItems.map((item) => ({
              foodItemId: item.foodItem.foodItemId,
              quantity: item.quantity,
            })),
            foodCombos: selectedFoodCombos.map((item) => ({
              comboId: item.foodCombo.comboId,
              quantity: item.quantity,
            })),
          };

          await createNewFoodBooking(foodData, response.bookingId);
        }

        if (user?.roles.includes("ROLE_EMPLOYEE")) {
          navigate(
            `/employee/booking/confirm/${movieId}/${showtimeDetail.showtimeDetailId}`
          );
        } else {
          navigate(
            `/booking/confirm/${movieId}/${showtimeDetail.showtimeDetailId}`
          );
        }
      }
    } catch (error) {
      toast.error("Đặt vé thất bại. Vui lòng thử lại.");
      console.error(error);
    }
  };

  const startDate = new Date(showtimeDetail.startTime);

  const formattedDate = startDate.toLocaleDateString("vi-VN");
  const formattedTime = startDate.toLocaleTimeString("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  });

  const selectedFoods = [
    ...selectedFoodItems.map((item) => ({
      id: item.foodItem.foodItemId,
      name: item.foodItem.name,
      price: item.foodItem.price,
      quantity: item.quantity,
      type: "food" as const,
    })),
    ...selectedFoodCombos.map((item) => ({
      id: item.foodCombo.comboId,
      name: item.foodCombo.name,
      price: item.foodCombo.price,
      quantity: item.quantity,
      type: "combo" as const,
    })),
  ];

  const totalQuantity = selectedFoods.reduce((sum, f) => sum + f.quantity, 0);
  const totalFoodAmount = selectedFoods.reduce(
    (sum, f) => sum + f.price * f.quantity,
    0
  );

  return (
    <div className={styles.bookingSummary}>
      <div className={styles.summaryHeader}>
        <h2 className={styles.summaryTitle}>Booking Summary</h2>
        <div className={styles.movieInfo}>
          <div className={styles.movieTitle}>{movieTitle}</div>
          <div className={styles.movieDetails}>
            {formattedDate} {formattedTime} • {showtimeDetail.roomName}
          </div>
        </div>
      </div>

      <Divider />
      <div className={styles.section}>
        <h4 className={styles.sectionTitle}>
          Selected Seats ({selectedSeats.length})
        </h4>
        {selectedSeats.length === 0 ? (
          <div className={styles.emptyState}>No seats selected</div>
        ) : (
          <div className={styles.seatsList}>
            {selectedSeats.map((seat) => (
              <div key={seat.seatId} className={styles.seatItem}>
                <span className={styles.seatInfo}>
                  {seat.seatNumber}
                  <Tag color={seat.seatType === "VIP" ? "gold" : "blue"}>
                    {seat.seatType.toUpperCase()}
                  </Tag>
                </span>
                <span className={styles.seatPrice}>
                  {seat.price.toLocaleString("vi-VN")} đ
                </span>
              </div>
            ))}
          </div>
        )}
      </div>

      {selectedFoodItems.length > 0 || selectedFoodCombos.length > 0 ? (
        <>
          <Divider />
          <div className={styles.section}>
            <h4 className={styles.sectionTitle}>
              Food & Beverages ({totalQuantity})
            </h4>
            {selectedFoods.length === 0 ? (
              <div className={styles.emptyState}>No foods selected</div>
            ) : (
              <div className={styles.foodsList}>
                {selectedFoods.map((food, index) => (
                  <div
                    key={`${food.type}-${food.id}-${index}`}
                    className={styles.foodItem}
                  >
                    <div className={styles.seatInfo}>
                      <div className={styles.foodQuantity}>
                        {food.quantity}x
                      </div>
                      <span className={styles.foodName}>{food.name}</span>
                      <Tag color={food.type === "combo" ? "orange" : "green"}>
                        {food.type === "combo" ? "Combo" : "Individual"}
                      </Tag>
                    </div>
                    <div className={styles.foodPrice}>
                      {(food.price * food.quantity).toLocaleString("vi-VN")} đ
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </>
      ) : null}

      <Divider />

      <div className={styles.totalSection}>
        <div className={styles.totalRow}>
          <span>Seats Total:</span>
          <span>{totalSeatAmount.toLocaleString("vi-VN")} đ</span>
        </div>

        {totalFoodAmount > 0 && (
          <div className={styles.totalRow}>
            <span>Food Total:</span>
            <span>{totalFoodAmount.toLocaleString("vi-VN")} đ</span>
          </div>
        )}

        {/*<div className={styles.totalRow}>*/}
        {/*  <span>Service Fee:</span>*/}
        {/*  <span>10,000 đ</span>*/}
        {/*</div>*/}

        <div className={`${styles.totalRow} ${styles.grandTotal}`}>
          <span>Grand Total:</span>
          <span>
            {(totalSeatAmount + totalFoodAmount).toLocaleString("vi-VN")} đ
          </span>
        </div>
      </div>

      <div className={styles.bookingActions}>
        <div style={{ display: "flex", gap: "10px" }}>
          {tabs === "Food" ? (
            <button
              className={styles.bookButton}
              onClick={() => changeTab?.("Seat")}
              disabled={selectedSeats.length === 0}
            >
              Back
            </button>
          ) : (
            <>
              {selectedSeats.length > 0 && (
                <button
                  className={styles.clearButton}
                  onClick={onClearSelection}
                >
                  Clear Selection
                </button>
              )}
            </>
          )}
          <button
            className={styles.bookButton}
            onClick={() => {
              if (tabs === "Food") {
                handleBooking().then();
              } else {
                changeTab("Food");
              }
            }}
            disabled={selectedSeats.length === 0}
          >
            Continue
          </button>
        </div>
      </div>
    </div>
  );
};

export interface FoodBookingSectionProps {
  selectedFoodItems: SelectedFoodItems[];
  selectedFoodCombos: SelectedFoodCombos[];
}

export const FoodBookingSection: React.FC<FoodBookingSectionProps> = ({
  selectedFoodItems,
  selectedFoodCombos,
}) => {
  const { createNewFoodBooking } = useBooking();
  const navigate = useNavigate();

  const selectedFoods = [
    ...selectedFoodItems.map((item) => ({
      id: item.foodItem.foodItemId,
      name: item.foodItem.name,
      price: item.foodItem.price,
      quantity: item.quantity,
      type: "food" as const,
    })),
    ...selectedFoodCombos.map((item) => ({
      id: item.foodCombo.comboId,
      name: item.foodCombo.name,
      price: item.foodCombo.price,
      quantity: item.quantity,
      type: "combo" as const,
    })),
  ];

  const totalQuantity = selectedFoods.reduce((sum, f) => sum + f.quantity, 0);
  const totalAmount = selectedFoods.reduce(
    (sum, f) => sum + f.price * f.quantity,
    0
  );

  const handleBooking = async () => {
    if (selectedFoodItems.length === 0 && selectedFoodCombos.length === 0) {
      toast.warning("Please select at least one food");
      return;
    }

    try {
      const foodData: BookingFoodsRequest = {
        foodItems: selectedFoodItems.map((item) => ({
          foodItemId: item.foodItem.foodItemId,
          quantity: item.quantity,
        })),
        foodCombos: selectedFoodCombos.map((item) => ({
          comboId: item.foodCombo.comboId,
          quantity: item.quantity,
        })),
      };

      let response: BookingStatusResponse | null = await createNewFoodBooking(
        foodData
      );

      if (!response) {
        await apiCancelBooking().then(async () => {
          response = await createNewFoodBooking(foodData);
        });
      }

      if (response) {
        const expiryTime = new Date(Date.now() + 2 * 60 * 1000);
        console.log("VCL, ", expiryTime);
        localStorage.setItem("confirmExpiryTime", expiryTime.toISOString());
        navigate("/employee/booking/confirm-booking-food-only");
      }
    } catch (error) {
      toast.error("Đặt vé thất bại. Vui lòng thử lại.");
      console.error(error);
    }
  };

  return (
    <div className={styles.bookingSummary}>
      <div className={styles.section}>
        <h4 className={styles.sectionTitle}>
          Food & Beverages ({totalQuantity})
        </h4>
        {totalQuantity === 0 ? (
          <div className={styles.emptyState}>No foods selected</div>
        ) : (
          <div className={styles.foodsList}>
            {selectedFoods.map((food, idx) => (
              <div
                key={`${food.type}-${food.id}-${idx}`}
                className={styles.foodItem}
              >
                <div className={styles.seatInfo}>
                  <span className={styles.foodQuantity}>{food.quantity}x</span>
                  <span className={styles.foodName}>{food.name}</span>
                  <Tag color={food.type === "combo" ? "orange" : "green"}>
                    {food.type === "combo" ? "Combo" : "Individual"}
                  </Tag>
                </div>
                <div className={styles.foodPrice}>
                  {(food.price * food.quantity).toLocaleString("vi-VN")} đ
                </div>
              </div>
            ))}
          </div>
        )}
        <Divider />
        <div className={styles.totalSection}>
          <div className={styles.totalRow}>
            <span>Food Total:</span>
            <div className={styles.foodPrice}>
              <span>{totalAmount.toLocaleString("vi-VN")} đ</span>
            </div>
          </div>
        </div>
        <div className={styles.bookingActions}>
          <div style={{ display: "flex", gap: "10px" }}>
            <button
              className={styles.bookButton}
              onClick={() => handleBooking()}
              disabled={
                selectedFoodItems.length === 0 &&
                selectedFoodCombos.length === 0
              }
            >
              Order
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
