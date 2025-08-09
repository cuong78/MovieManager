import React, { useState } from "react";
import { FoodCombo, FoodItem } from "../../../interfaces/modules/booking.ts";
import { Coffee } from "lucide-react";
import styles from "../module-css/PaymentSuccess.module.css";
import { SectionCard } from "./SectionCard.tsx";

interface FoodInfoBarProps {
  foodItems?: FoodItem[]; // optional
  foodCombos?: FoodCombo[]; // optional
}

export const FoodInfoBar: React.FC<FoodInfoBarProps> = ({
  foodItems = [],
  foodCombos = [],
}) => {
  const [expanded, setExpanded] = useState<boolean>(
    foodItems.length + foodCombos.length > 0 &&
      foodItems.length + foodCombos.length < 5
  );

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND",
    }).format(amount);
  };

  return (
    <SectionCard
      title={
        <>
          <Coffee size={18} />
          Đồ ăn & Thức uống
        </>
      }
      count={foodItems.length + foodCombos.length}
      expanded={expanded}
      onUnexpanded={setExpanded}
    >
      <div className={styles.foodsList}>
        {foodItems.map((item) => (
          <div key={item.id} className={styles.foodItem}>
            <div className={styles.foodInfo}>
              <span className={styles.foodQuantity}>{item.quantity}x</span>
              <span className={styles.foodName}>{item.name}</span>
              <span className={`${styles.foodType} ${styles.item}`}>Lẻ</span>
            </div>
            <span className={styles.foodPrice}>
              {formatCurrency(item.unitPrice * item.quantity)}
            </span>
          </div>
        ))}
        {foodCombos.map((combo) => (
          <div key={combo.id} className={styles.foodItem}>
            <div className={styles.foodInfo}>
              <span className={styles.foodQuantity}>{combo.quantity}x</span>
              <span className={styles.foodName}>{combo.name}</span>
              <span className={`${styles.foodType} ${styles.combo}`}>
                Combo
              </span>
            </div>
            <span className={styles.foodPrice}>
              {formatCurrency(combo.unitPrice * combo.quantity)}
            </span>
          </div>
        ))}
      </div>
    </SectionCard>
  );
};
