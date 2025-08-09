import React from 'react';
import styles from './SeatGrid.module.css';
import {SeatResponse} from "../../interfaces/modules/seat.ts";

interface SeatGridProps {
  seatHang: number;
  seatCot: number;
  seats: SeatResponse[];
  onSeatSelect: (seat: SeatResponse) => void;
  selectedSeats: SeatResponse[];
}

const SeatGrid: React.FC<SeatGridProps> = ({seats, onSeatSelect, selectedSeats,}) => {
  const selectedSeatIds = new Set(selectedSeats.map(seat => seat.seatId));

  const getSeatClassName = (seat: SeatResponse): string => {
    const baseClass = styles.seat;

    const statusClass = selectedSeatIds.has(seat.seatId)
        ? styles.seatSelected
        : styles[`seat${capitalize(seat.seatStatus)}`];

    const typeClass = styles[`seat${capitalize(seat.seatType)}`];

    return `${baseClass} ${statusClass} ${typeClass}`;
  };

  const handleSeatClick = (seat: SeatResponse) => {
    // if (seat.seatStatus !== 'AVAILABLE') return;
    onSeatSelect(seat);
  };

  const seatsByRow = seats.reduce((acc, seat) => {
    const row = seat.seatNumber[0]; // Giả định row là ký tự đầu (A, B, C...)
    if (!acc[row]) acc[row] = [];
    acc[row].push(seat);
    return acc;
  }, {} as Record<string, SeatResponse[]>);

  const sortedRows = Object.keys(seatsByRow).sort();

  sortedRows.forEach(row => {
    seatsByRow[row].sort((a, b) => {
      const getNumber = (s: string) => parseInt(s.slice(1)); // seatNumber = A1, A2 => 1, 2
      return getNumber(a.seatNumber) - getNumber(b.seatNumber);
    });
  });

  const getLegendSeatClass = (
      type: SeatResponse['seatType'],
      status: SeatResponse['seatStatus']
  ): string => {
    const baseClass = styles.legendSeat;
    const statusClass = styles[`seat${capitalize(status)}`];
    const typeClass = styles[`seat${capitalize(type)}`];

    return `${baseClass} ${statusClass} ${typeClass}`;
  };

  const capitalize = (str: string) =>
      str.charAt(0).toUpperCase() + str.slice(1).toLowerCase();

  const normalSeatPrice = seats.find(
      seat => seat.seatType === 'NORMAL' && seat.seatStatus === 'AVAILABLE'
  )?.price ?? 0;

  const vipSeatPrice = seats.find(
      seat => seat.seatType === 'VIP' && seat.seatStatus === 'AVAILABLE'
  )?.price ?? 0;

  const formatVND = (price: number) =>
      new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);

  return (
      <div className={styles.seatGrid}>
        <div className={styles.screen}></div>

        <div className={styles.seatsContainer}>
          {sortedRows.map(row => (
              <div key={row} className={styles.seatRow}>
                <div className={styles.rowLabel}>{row}</div>
                <div className={styles.seatsInRow}>
                  {seatsByRow[row].map(seat => (
                      <button
                          key={seat.seatId}
                          className={getSeatClassName(seat)}
                          onClick={() => handleSeatClick(seat)}
                          disabled={seat.seatStatus !== 'AVAILABLE' && seat.seatStatus !== 'SELECTED'}
                          aria-label={`Seat ${seat.seatNumber}, ${seat.seatType}, $${seat.price}`}
                          title={`${seat.seatNumber} - ${seat.seatType} - $${seat.price}`}
                      >
                        {seat.seatNumber.slice(1)}
                      </button>
                  ))}
                </div>
              </div>
          ))}
        </div>

        <div className={styles.legend}>
          <div className={styles.legendItem}>
            <div className={getLegendSeatClass('NORMAL', 'AVAILABLE')}></div>
            <span className={styles.legendText}>
      Standard ({formatVND(normalSeatPrice)})
    </span>
          </div>

          <div className={styles.legendItem}>
            <div className={getLegendSeatClass('VIP', 'AVAILABLE')}></div>
            <span className={styles.legendText}>
      Vip ({formatVND(vipSeatPrice)})
    </span>
          </div>

          <div className={styles.legendItem}>
            <div className={getLegendSeatClass('NORMAL', 'BOOKING')}></div>
            <span className={styles.legendText}>Booked</span>
          </div>

          <div className={styles.legendItem}>
            <div className={getLegendSeatClass('NORMAL', 'UNAVAILABLE')}></div>
            <span className={styles.legendText}>Unavailable</span>
          </div>

          {/*<div className={styles.legendItem}>*/}
          {/*  <div className={getLegendSeatClass('NORMAL', 'OCCUPIED')}></div>*/}
          {/*  <span className={styles.legendText}>Occupied</span>*/}
          {/*</div>*/}

          <div className={styles.legendItem}>
            <div className={getLegendSeatClass('NORMAL', 'SELECTED')}></div>
            <span className={styles.legendText}>Normal Selected</span>
          </div>

          <div className={styles.legendItem}>
            <div className={getLegendSeatClass('VIP', 'SELECTED')}></div>
            <span className={styles.legendText}>Normal Selected</span>
          </div>
        </div>
      </div>
  );
};

export default SeatGrid;