import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useMovieList } from "../../../hooks/modules/useMovie.ts";
import styles from "./MovieList.module.css";
import {
  MovieResponse,
  NowShowingMovie,
  ShortMovieResponse,
} from "../../../interfaces/modules/movie.ts";
import Swiper from "swiper";
import {
  Pagination as SwiperPagination,
  Autoplay,
  Navigation,
} from "swiper/modules";
import { MoviePoster } from "../Movie.tsx";
import { Empty, Pagination } from "antd";
import { LoadingComponent } from "../../common/Loading.tsx";
import { GrFormNext, GrFormPrevious } from "react-icons/gr";
import { useShowtimeDetail } from "../../../hooks/modules/useShowtimeDetail.ts";
import { apiGetMovieDetailById } from "../../../apis/modules/apiMovie.ts";
import { ShowTimeDetailResponse } from "../../../interfaces/modules/showtimeDetail.ts";
import dayjs from "dayjs";

interface MovieListProps {
  listType: "All" | "Banner";
  viewType: "UpComing" | "ComingSoon";
  searchKey?: string;
  pageSize: number;
}

export const MovieList: React.FC<MovieListProps> = ({
  listType,
  viewType,
  searchKey,
  pageSize,
}) => {
  const [currentPage, setCurrentPage] = useState<number>(0);
  const {
    upComingMovies,
    comingSoonMovies,
    isLoading,
    movies :searchMovies,
    fetchUpcomingMovies,
    fetchComingSoonMovies,
    fetchSearchMovie,
  } = useMovieList();
  const navigate = useNavigate();
  const [movies, setMovies] = useState<ShortMovieResponse[] | MovieResponse[]>(
    []
  );

  useEffect(() => {
    const trimmedKey = searchKey?.trim() ?? "";

    if (trimmedKey !== "") {
      fetchSearchMovie(trimmedKey, viewType, currentPage, pageSize).then();
    } else {
      if (viewType === "UpComing") {
        fetchUpcomingMovies(currentPage, pageSize).then();
      } else {
        fetchComingSoonMovies(currentPage, pageSize).then();
      }
    }
  }, [searchKey, viewType, currentPage, pageSize]);

  useEffect(() => {
    const trimmedKey = searchKey?.trim() ?? "";

    if (trimmedKey !== "" && searchMovies) {
      setMovies(searchMovies);
    } else if (viewType === "UpComing" && upComingMovies) {
      setMovies(upComingMovies.movies);
    } else if (viewType === "ComingSoon" && comingSoonMovies) {
      setMovies(comingSoonMovies.movies);
    }
  }, [searchMovies, upComingMovies, comingSoonMovies, searchKey, viewType]);

  useEffect(() => {
    setCurrentPage(0);
  }, [searchKey, viewType]);

  return (
    <div
      className={styles.mainContainer}
      style={listType === "All" ? { paddingBottom: "50px" } : {}}
    >
      <div
        className={styles.movieListContainer}
        style={{ paddingBottom: listType === "Banner" ? "30px" : undefined }}
      >
        {isLoading ? (
          <div style={{ minHeight: "1404px" }}>
            <LoadingComponent type="Component" />
          </div>
        ) : movies.length === 0 ? (
          <div className={styles.noMoviesContainer}>
            <Empty description="No movies available" />
          </div>
        ) : (
          <div
            className={styles.movieListWrapper}
            style={{
              display: "grid",
              gridTemplateColumns: `repeat(4, 1fr)`,
              gap: "24px",
              justifyItems: "center",
            }}
          >
            {movies.map((movie) => (
              <MoviePoster
                key={movie.movieId}
                movieId={movie.movieId}
                title={movie.title}
                posterUrl={movie.posterUrl}
                ageRating={movie.ageRating}
                rating={movie.rating}
                view="Banner"
              />
            ))}
          </div>
        )}

        {listType === "Banner" && !isLoading && movies.length > 0 && (
          <div
            style={{
              width: "100%",
              display: "flex",
              justifyContent: "center",
              paddingTop: "30px",
            }}
          >
            <button
              className={styles.viewMoreBtn}
              onClick={() => navigate("/movies")}
            >
              View More {">>"}
            </button>
          </div>
        )}

        {listType === "All" && !isLoading && (
          <div
            style={{
              display: "flex",
              justifyContent: "center",
              paddingTop: 24,
              width: "100%",
            }}
          >
            <Pagination
              current={currentPage + 1}
              pageSize={pageSize}
              total={
                viewType === "UpComing"
                  ? upComingMovies?.movieCount || 0
                  : comingSoonMovies?.movieCount || 0
              }
              onChange={(page) => setCurrentPage(page - 1)}
              showSizeChanger={false}
            />
          </div>
        )}
      </div>
    </div>
  );
};

export const NowShowing: React.FC = () => {
  useEffect(() => {
    const swiper = new Swiper(".swiper-movie", {
      modules: [Autoplay, SwiperPagination, Navigation],
      loop: true,
      slidesPerView: 4,
      spaceBetween: 20,
      autoplay: {
        delay: 3000,
        disableOnInteraction: false,
        pauseOnMouseEnter: true,
      },
      navigation: {
        nextEl: ".swiper-button-next",
        prevEl: ".swiper-button-prev",
      },
      speed: 600,
    });

    swiper.on("touchEnd", () => {
      swiper.autoplay.start();
    });

    return () => {
      swiper.destroy();
    };
  }, []);

  const { showtimeDetails, fetchShowtimeDetailByDate } = useShowtimeDetail();
  const [nowShowingMovies, setNowShowingMovies] = useState<NowShowingMovie[]>(
    []
  );
  const [dayOffset, setDayOffset] = useState(0);
  const [isSearching, setIsSearching] = useState(true);
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const targetDate = new Date();
    targetDate.setDate(targetDate.getDate() + dayOffset);
    const dateStr = dayjs(targetDate).format("YYYY-MM-DD");
    fetchShowtimeDetailByDate(dateStr).then();
  }, [dayOffset]);

  useEffect(() => {
    if (!isSearching || !showtimeDetails) return;

    const now = new Date();

    const uniqueMovieMap = new Map<number, ShowTimeDetailResponse>();

    const futureShowtimes = showtimeDetails
      .filter((s) => new Date(s.startTime) > now)
      .sort(
        (a, b) =>
          new Date(a.startTime).getTime() - new Date(b.startTime).getTime()
      );

    for (const s of futureShowtimes) {
      if (!uniqueMovieMap.has(s.movieId)) {
        uniqueMovieMap.set(s.movieId, s);
      }
      if (uniqueMovieMap.size >= 6) break;
    }

    const selectedShowtimes = Array.from(uniqueMovieMap.values());

    if (selectedShowtimes.length > 0) {
      const fetchAllMovieDetails = async () => {
        setLoading(true);

        try {
          const promises = selectedShowtimes.map(async (s) => {
            try {
              const movie = await apiGetMovieDetailById(s.movieId.toString());
              return {
                ...movie,
                startTime: s.startTime.toString(),
                showtimeId: s.showtimeId.toString(),
              } as NowShowingMovie;
            } catch (err) {
              console.error(`Error fetching movie ${s.movieId}`, err);
              return null;
            }
          });

          const results = (await Promise.all(promises)).filter(
            Boolean
          ) as NowShowingMovie[];
          setNowShowingMovies(results);
          setIsSearching(false);
        } finally {
          setLoading(false);
        }
      };

      fetchAllMovieDetails().then();
    } else {
      if (dayOffset < 7) {
        setDayOffset((prev) => prev + 1);
      } else {
        setIsSearching(false);
        setLoading(false);
      }
    }
  }, [showtimeDetails]);

  return (
    <div className={styles.mainContainer}>
      <div className={styles.btnPreFrame}>
        <div className={`swiper-button-prev ${styles.swiperButton}`}>
          <GrFormPrevious />
        </div>
      </div>
      <div className={styles.nowShowingContainer}>
        <div className={`swiper-movie ${styles.swiperMovie}`}>
          <div className="swiper-wrapper">
            {!loading ? (
              <>
                {nowShowingMovies.map((movie) => (
                  <div
                    className={"swiper-slide"}
                    onClick={() => navigate(`/movie/${movie.movieId}`)}
                  >
                    <div className={styles.time}>
                      <h4 className={styles.movieTime}>
                        {new Date(movie.startTime).toLocaleTimeString([], {
                          hour: "2-digit",
                          minute: "2-digit",
                          hour12: false,
                        })}
                      </h4>
                    </div>
                    <div className={styles.slideWrapper}>
                      <MoviePoster
                        key={movie.movieId}
                        title={movie.title}
                        posterUrl={movie.posterUrl}
                        rating={movie.rating}
                        ageRating={movie.ageRating}
                        trailerUrl={movie.trailerUrl}
                        movieId={movie.movieId}
                        view={"Banner"}
                      />
                    </div>
                  </div>
                ))}
              </>
            ) : (
              <div style={{ height: "510px" }}>
                <LoadingComponent type={"Component"} />
              </div>
            )}
          </div>
        </div>
      </div>

      <div className={styles.btnNexFrame}>
        <div className={`swiper-button-next ${styles.swiperButton}`}>
          <GrFormNext />
        </div>
      </div>
    </div>
  );
};
