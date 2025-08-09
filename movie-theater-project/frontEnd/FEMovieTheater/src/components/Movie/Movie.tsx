import React from "react";
import styles from "./Movie.module.css";
import { useNavigate } from "react-router-dom";
import { useAuthContext } from "../../context/AuthContext.tsx";

interface MovieDetailProps {
  movieId: string;
  title: string;
  posterUrl: string;
  ageRating: string;
  rating: number;
  trailerUrl?: string;
  view: "Banner" | "Detail";
  showBtn?: boolean;
}

export const MoviePoster: React.FC<MovieDetailProps> = ({
  movieId,
  title,
  posterUrl,
  ageRating,
  rating,
  view,
  showBtn = true,
}) => {
  const navigate = useNavigate();
  const { user } = useAuthContext();

  return (
    <div
      className={styles.posterContainer}
      onClick={() => {
        user?.roles.includes("ROLE_EMPLOYEE")
          ? navigate(`/employee/movie/${movieId}`)
          : navigate(`/movie/${movieId}`);
      }}
    >
      <div className={styles.posterWrapper}>
        <div className={styles.ageRatingBadge}>{ageRating}</div>
        <div className={styles.ratingBadge}>
          {Number(rating) % 1 === 0 ? `${rating}.0` : rating}
        </div>
        <img
          // style={view==='Detail' ? {width: "310px", height: "460px"} : {}}
          src={posterUrl}
          alt={title}
          className={styles.poster}
        />
        {showBtn && (
          <div>
            {view === "Banner" ? (
              <button
                className={styles.buyNowButton}
                onClick={() => navigate(`/movie/${movieId}`)}
              >
                Buy now
              </button>
            ) : null}
            <button
              style={view === "Detail" ? { right: "30%" } : {}}
              className={styles.trailerButton}
            >
              Trailer
            </button>
          </div>
        )}
      </div>
      {view === "Banner" ? (
        <h3 className={styles.movieTitle}>{title}</h3>
      ) : null}
    </div>
  );
};
