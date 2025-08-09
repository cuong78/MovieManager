import React from "react";
import styles from "../module-css/PaymentSuccess.module.css";
import {Calendar, Clock, MapPin} from "lucide-react";

interface MovieDetailBarProps {
    movieTitle: string;
    date: string;
    time: string
    roomName: string;
}

export const MovieDetailBar:React.FC<MovieDetailBarProps> = ({movieTitle, date, time, roomName}) => {

    return (
        <div className={styles.card}>
            <div className={styles.cardHeader}>
                <MapPin size={20}/>
                <h3>Thông Tin Phim</h3>
            </div>
            <div className={styles.movieInfo}>
                <h4 className={styles.movieTitle}>{movieTitle}</h4>
                <div className={styles.movieDetails}>
                    <div className={styles.detailItem}>
                        <Calendar size={16}/>
                        <span>{date}</span>
                    </div>
                    <div className={styles.detailItem}>
                        <Clock size={16}/>
                        <span>{time}</span>
                    </div>
                    <div className={styles.detailItem}>
                        <MapPin size={16}/>
                        <span>{roomName}</span>
                    </div>
                </div>
            </div>
        </div>
    )
}