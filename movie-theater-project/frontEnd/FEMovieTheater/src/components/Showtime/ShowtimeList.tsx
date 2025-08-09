import React from 'react';
import styles from './ShowtimeList.module.css';
import { ClockCircleOutlined } from '@ant-design/icons';
import {parseISO, isToday, format} from "date-fns";
import { vi } from 'date-fns/locale';
import {useNavigate} from "react-router-dom";
import {ShowTimeDates} from "../../interfaces/modules/movie.ts";

interface ShowtimeTableProps {
  showtimes: ShowTimeDates[];
  movieId: string;
}

export const ShowtimeList: React.FC<ShowtimeTableProps> = ({ showtimes, movieId }) => {
    const navigate = useNavigate();
  return (
      <div className={styles.showtimeSection}>
        <h2 className={styles.sectionTitle}>Lịch Chiếu</h2>
        <div className={styles.dateList}>
          {showtimes.map((day, index) => {
            const dateObj = parseISO(day.date);
            const label = isToday(dateObj)
                ? 'Hôm nay'
                : format(dateObj, 'EEEE', { locale: vi });
            const dateFormatted = format(dateObj, 'dd/MM');

            return (
                <div key={index} className={styles.dateGroup}>
                  <div className={styles.dateLabel}>
                    <div className={styles.weekday}>{label}</div>
                    <div className={styles.day}>{dateFormatted}</div>
                  </div>
                  <div className={styles.timeSlots}>
                    {day.showTimes.map((show) => (
                        <button key={show.showtimeId} className={styles.timeButton} onClick={() => navigate(`/booking/select-seat/${movieId}/${show.showtimeId}`)}>
                          <ClockCircleOutlined className={styles.clockIcon} />
                          {show.time.slice(0, 5)}
                        </button>
                    ))}
                  </div>
                </div>
            );
          })}
        </div>
      </div>
  );
};

