import React from 'react';
import { Clock, Calendar, MapPin } from 'lucide-react';
import styles from './ShortMovieInfo.module.css';
import {MovieDetailResponse} from "../../interfaces/modules/movie.ts";

interface MovieInfoProps {
    movieDetail: MovieDetailResponse;
    room: string;
    startTime: string;
}

const ShortMovieInfo: React.FC<MovieInfoProps> = ({movieDetail, room, startTime}) => {
    const startDate = new Date(startTime);

    const formattedDate = startDate.toLocaleDateString('vi-VN'); // Ví dụ: 21/06/2025
    const formattedTime = startDate.toLocaleTimeString('vi-VN', {
        hour: '2-digit',
        minute: '2-digit',
        hour12: false,
    }); // Ví dụ: 21:30

    return (
        <div className={styles.movieInfo}>
            <div className={styles.movieHeader}>
                <div className={styles.posterWrapper}>
                    <img
                        src={movieDetail.posterUrl}
                        alt={`${movieDetail.title} poster`}
                        className={styles.moviePoster}
                    />
                    <div className={styles.ratingBadge}>{movieDetail.ageRating}</div>
                </div>
                <div className={styles.movieDetails}>
                    <h1 className={styles.movieTitle}>{movieDetail.title}</h1>
                    <div className={styles.movieMeta}>
                        <div className={styles.metaItem}>
                            <Clock size={16} style={{color: "#007aff"}}/>
                            <span>{movieDetail.runningTime} phút</span>
                        </div>
                        <div className={styles.metaItem}>
                            <Calendar size={16} style={{color: "#007aff"}}/>
                            <span>{formattedDate}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <Clock size={16} style={{color: "#007aff"}}/>
                            <span>{formattedTime}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <MapPin size={16} style={{color: "#007aff"}}/>
                            <span>{room}</span>
                        </div>
                    </div>
                    <div className={styles.genreTags}>
                        {movieDetail.genres.map(genre => (
                            <span key={genre} className={styles.genreTag}>
                {genre}
              </span>
                        ))}
                    </div>
                    <p className={styles.movieDescription}>{movieDetail.description}</p>
                </div>
            </div>
        </div>
    );
};

export default ShortMovieInfo;