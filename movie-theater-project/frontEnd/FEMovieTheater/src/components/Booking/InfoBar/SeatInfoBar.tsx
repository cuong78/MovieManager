import React, { useState } from "react";
import { Seats } from "../../../interfaces/modules/booking.ts";
import styles from "../module-css/BookingConfirmation.module.css";
import { SectionCard } from "./SectionCard.tsx";
import { Ticket } from "lucide-react";

interface SeatInfoBarProps {
  seats: Seats[];
}

export const SeatInfoBar: React.FC<SeatInfoBarProps> = ({ seats }) => {
  const [expanded, setExpanded] = useState<boolean>(
    seats.length > 0 && seats.length < 5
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
          <Ticket size={18} /> Thông tin ghế
        </>
      }
      count={seats.length}
      expanded={expanded}
      onUnexpanded={setExpanded}
    >
      <div className={styles.seatsList}>
        {seats.map((seat) => (
          <div key={seat.seatNumber} className={styles.seatItem}>
            <div className={styles.seatInfo}>
              <span className={styles.seatNumber}>{seat.seatNumber}</span>
              <span
                className={`${styles.seatType} ${
                  styles[seat.type.toLowerCase()]
                }`}
              >
                {seat.type}
              </span>
            </div>
            <span key={seat.seatNumber} className={styles.seatPrice}>
              {formatCurrency(seat.price)}
            </span>
          </div>
        ))}
      </div>
    </SectionCard>
  );
};
