import React, { useEffect } from "react";
import { CheckCircle } from "lucide-react";
import styles from "./module-css/BookingConfirmation.module.css";
import {
  FoodCombo,
  FoodItem,
  Seats,
} from "../../interfaces/modules/booking.ts";
import { PromotionResponse } from "../../interfaces/modules/promotion.ts";
import { CouponResponse } from "../../interfaces/modules/coupon.ts";

interface PriceBreakdownProps {
  seats: Seats[];
  foodItems: FoodItem[];
  foodCombos: FoodCombo[];
  serviceFee?: number;
  selectedPromotion?: PromotionResponse | null;
  selectedCoupon?: CouponResponse | null;
  formatCurrency: (value: number) => string;
  setTotal?: (total: number) => void;
  selectPoint?: number;
  setFinalPrice?: (price: number) => void;
  rankDiscount: number;
}

const PriceBreakdown: React.FC<PriceBreakdownProps> = ({
  seats,
  foodItems,
  foodCombos,
  serviceFee = 0,
  selectedPromotion,
  selectedCoupon,
  formatCurrency,
  setTotal,
  selectPoint = 0,
  setFinalPrice,
  rankDiscount,
}) => {
  const totalSeats = seats.reduce((sum, t) => sum + t.price, 0);
  const totalFoods = [...foodItems, ...foodCombos].reduce(
    (sum, x) => sum + x.unitPrice * x.quantity,
    0
  );
  const subtotal = totalSeats + totalFoods;

  const calculateDiscount = (): number => {
    if (selectedPromotion) {
      return Math.floor(subtotal * (selectedPromotion.discountValue / 100));
    } else if (selectedCoupon) {
      return Math.floor(subtotal * (selectedCoupon.discountValue / 100));
    }
    return 0;
  };

  const calculatePointDiscount = (): number => {
    return selectPoint > 0 ? selectPoint * 1000 : 0;
  };
  
  const calculateRankDiscount = (): number => {
    return rankDiscount > 0 ? subtotal * (rankDiscount / 100) : 0;
  }

  const discount = calculateDiscount();
  const pointDiscount = calculatePointDiscount();
  const loyaltyDiscount = calculateRankDiscount();
  const finalTotalBeforePoints = subtotal + serviceFee - discount;
  const finalTotal = finalTotalBeforePoints - pointDiscount - loyaltyDiscount;

  // Chuyển tất cả setState ra trong effect
  useEffect(() => {
    if (setTotal) {
      setTotal(finalTotalBeforePoints);
    }
    if (setFinalPrice) {
      setFinalPrice(finalTotal);
    }
  }, [finalTotalBeforePoints, finalTotal, setTotal, setFinalPrice]);

  return (
    <div className={styles.card}>
      <div className={styles.cardHeader}>
        <CheckCircle size={18} />
        <h3>Chi Tiết Giá</h3>
      </div>
      <div className={styles.priceBreakdown}>
        <div className={styles.priceRow}>
          <span>Tổng ghế:</span>
          <span>{formatCurrency(totalSeats)}</span>
        </div>

        {(foodItems.length > 0 || foodCombos.length > 0) && (
          <div className={styles.priceRow}>
            <span>Tổng đồ ăn & combo:</span>
            <span>{formatCurrency(totalFoods)}</span>
          </div>
        )}

        {rankDiscount > 0 && (
          <div className={`${styles.priceRow} ${styles.discount}`}>
            <span>Giảm giá theo hạng:</span>
            <span>-{formatCurrency(loyaltyDiscount)}</span>
          </div>
        )}

        {discount > 0 && (
          <div className={`${styles.priceRow} ${styles.discount}`}>
            <span>Giảm giá:</span>
            <span>-{formatCurrency(discount)}</span>
          </div>
        )}

        {pointDiscount > 0 && (
          <div className={`${styles.priceRow} ${styles.discount}`}>
            <span>Quy đổi điểm:</span>
            <span>-{formatCurrency(pointDiscount)}</span>
          </div>
        )}

        <div className={`${styles.priceRow} ${styles.total}`}>
          <span>Tổng cộng:</span>
          <span>{formatCurrency(finalTotal)}</span>
        </div>
      </div>
    </div>
  );
};

export default PriceBreakdown;
