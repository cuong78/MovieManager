import React, { useEffect } from "react";
import { LoadingComponent } from "../common/Loading.tsx";
import styles from "../../pages/PublicPage/module-css/MovieDetailPage.module.css";
import { MoviePoster } from "./Movie.tsx";
import { MovieInfo } from "../common/Text.tsx";
import { ShowtimeList } from "../Showtime/ShowtimeList.tsx";
import { useMovieShowtime } from "../../hooks";
import FeedbackList from "./FeedbackList";

interface MovieDetailInfoProps {
  movieId: string;
}

export const MovieDetailInfo: React.FC<MovieDetailInfoProps> = ({
  movieId,
}) => {
  const {
    isLoading,
    dates,
    movieDetail,
    fetchShowtimeDates,
    fetchMovieDetail,
  } = useMovieShowtime();

  useEffect(() => {
    if (movieId) {
      fetchShowtimeDates(movieId).then();
      fetchMovieDetail(movieId).then();
    }
  }, []);

  return (
    <div>
      {isLoading ? (
        <>
          <LoadingComponent type={"Component"} />
        </>
      ) : (
        <>
          {movieDetail && dates ? (
            <>
              <div className={styles.pageContainer}>
                <div className={styles.mainContent}>
                  <div className={styles.movieHeader}>
                    {movieDetail ? (
                      <>
                        <div style={{ width: "310px", height: "460px" }}>
                          <MoviePoster
                            title={movieDetail.title}
                            posterUrl={movieDetail.posterUrl}
                            movieId={movieDetail.movieId}
                            ageRating={movieDetail.ageRating}
                            rating={movieDetail.rating}
                            view={"Detail"}
                          />
                        </div>

                        <div>
                          <MovieInfo movie={movieDetail} />
                          <ShowtimeList
                            showtimes={dates}
                            movieId={movieDetail.movieId}
                          />
                        </div>
                      </>
                    ) : null}
                  </div>
                </div>
              </div>
              {/* Feedback section */}
              <FeedbackList movieId={movieId} />
            </>
          ) : null}
        </>
      )}
    </div>
  );
};
