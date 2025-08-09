import React, { useEffect, useState } from "react";
import Swiper from "swiper";
import { Autoplay, Pagination } from "swiper/modules";
import styles from "./Banner.module.css";
import {
  MovieDetailResponse,
  ShortMovieDataResponse,
} from "../../interfaces/modules/movie.ts";
import { useNavigate } from "react-router-dom";
import { Star } from "lucide-react";
import { ClockCircleOutlined } from "@ant-design/icons";
import { useMovieList } from "../../hooks/index.ts";
import { apiGetMovieDetailById } from "../../apis/index.ts";

export const MainBanner: React.FC = () => {
  const { upComingMovies, fetchUpcomingMovies } = useMovieList();
  const [movieGradients, setMovieGradients] = useState<{
    [key: number]: string;
  }>({});
  const [movieDetails, setMovieDetails] = useState<MovieDetailResponse[]>([]);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchMovieDetails = async () => {
      if (upComingMovies && upComingMovies.movieCount > 0) {
        const detailPromises = upComingMovies.movies.map((movie) =>
          apiGetMovieDetailById(movie.movieId)
        );

        const results = await Promise.all(detailPromises);
        const validResults = results.filter(
          (detail): detail is MovieDetailResponse =>
            detail !== null && detail !== undefined
        );

        setMovieDetails(validResults);
      }
    };

    fetchMovieDetails();
  }, [upComingMovies]);

  // Hàm tạo gradient dựa trên movie ID (fallback)
  const getGradientByMovieId = (movieId: number) => {
    const hue = (movieId * 137.5) % 360; // Golden angle cho màu đều
    const hue2 = (hue + 60) % 360; // Màu bổ sung
    return `linear-gradient(135deg, hsl(${hue}, 70%, 60%) 0%, hsl(${hue2}, 70%, 50%) 100%)`;
  };

  // Hàm extract màu chủ đạo từ ảnh
  const extractDominantColor = (
    imageUrl: string,
    movieId: number
  ): Promise<string> => {
    return new Promise((resolve) => {
      const img = new Image();
      img.crossOrigin = "anonymous";

      img.onload = () => {
        try {
          const canvas = document.createElement("canvas");
          const ctx = canvas.getContext("2d");

          if (!ctx) {
            resolve(getGradientByMovieId(movieId));
            return;
          }

          canvas.width = img.width;
          canvas.height = img.height;
          ctx.drawImage(img, 0, 0);

          const imageData = ctx.getImageData(0, 0, canvas.width, canvas.height);
          const data = imageData.data;

          // Tạo color frequency map
          const colorCount: { [key: string]: number } = {};

          // Sample pixels (lấy mẫu mỗi 10 pixel để tăng hiệu suất)
          for (let i = 0; i < data.length; i += 40) {
            const r = data[i];
            const g = data[i + 1];
            const b = data[i + 2];
            const a = data[i + 3];

            // Bỏ qua pixel trong suốt hoặc quá sáng/tối
            if (
              a < 125 ||
              (r > 240 && g > 240 && b > 240) ||
              (r < 15 && g < 15 && b < 15)
            ) {
              continue;
            }

            // Làm tròn màu để group tương tự
            const roundedR = Math.round(r / 10) * 10;
            const roundedG = Math.round(g / 10) * 10;
            const roundedB = Math.round(b / 10) * 10;

            const colorKey = `${roundedR},${roundedG},${roundedB}`;
            colorCount[colorKey] = (colorCount[colorKey] || 0) + 1;
          }

          // Tìm màu có frequency cao nhất
          let dominantColor = "";
          let maxCount = 0;

          for (const [color, count] of Object.entries(colorCount)) {
            if (count > maxCount) {
              maxCount = count;
              dominantColor = color;
            }
          }

          if (dominantColor) {
            const [r, g, b] = dominantColor.split(",").map(Number);

            // Chuyển RGB sang HSL
            const hsl = rgbToHsl(r, g, b);
            const hue = hsl[0];
            const saturation = Math.max(50, hsl[1]); // Đảm bảo màu đủ sống động
            const lightness = Math.min(Math.max(45, hsl[2]), 65); // Điều chỉnh độ sáng

            // Tạo gradient với 2 màu bổ sung
            const hue2 = (hue + 45) % 360;
            const hue3 = (hue - 30 + 360) % 360;

            const gradient = `linear-gradient(135deg, 
              hsl(${hue}, ${saturation}%, ${lightness}%) 0%, 
              hsl(${hue2}, ${saturation - 10}%, ${lightness - 10}%) 50%,
              hsl(${hue3}, ${saturation - 5}%, ${lightness - 5}%) 100%)`;

            resolve(gradient);
          } else {
            resolve(getGradientByMovieId(movieId));
          }
        } catch (error) {
          console.error("Error extracting color:", error);
          resolve(getGradientByMovieId(movieId));
        }
      };

      img.onerror = () => {
        resolve(getGradientByMovieId(movieId));
      };

      img.src = imageUrl;
    });
  };

  // Hàm chuyển RGB sang HSL
  const rgbToHsl = (
    r: number,
    g: number,
    b: number
  ): [number, number, number] => {
    r /= 255;
    g /= 255;
    b /= 255;

    const max = Math.max(r, g, b);
    const min = Math.min(r, g, b);
    let h = 0;
    let s = 0;
    const l = (max + min) / 2;

    if (max !== min) {
      const d = max - min;
      s = l > 0.5 ? d / (2 - max - min) : d / (max + min);

      switch (max) {
        case r:
          h = (g - b) / d + (g < b ? 6 : 0);
          break;
        case g:
          h = (b - r) / d + 2;
          break;
        case b:
          h = (r - g) / d + 4;
          break;
      }
      h /= 6;
    }

    return [Math.round(h * 360), Math.round(s * 100), Math.round(l * 100)];
  };

  useEffect(() => {
    fetchUpcomingMovies(0, 7);

    const swiper = new Swiper(".swiper", {
      modules: [Autoplay, Pagination],
      loop: true,
      centeredSlides: true,
      slidesPerView: "auto",
      spaceBetween: 20,
      autoplay: {
        delay: 2000,
        disableOnInteraction: false,
        pauseOnMouseEnter: true,
      },
      effect: "slide",
      speed: 600,
    });

    swiper.on("touchEnd", () => {
      swiper.autoplay.start();
    });

    return () => {
      swiper.destroy();
    };
  }, []);

  // Extract màu cho tất cả movies khi data được load
  useEffect(() => {
    if (upComingMovies && upComingMovies.movies.length > 0) {
      const extractColors = async () => {
        const gradients: { [key: number]: string } = {};

        for (const movie of upComingMovies.movies) {
          try {
            const gradient = await extractDominantColor(
              movie.posterUrl,
              parseInt(movie.movieId)
            );
            gradients[parseInt(movie.movieId)] = gradient;
          } catch (error) {
            console.error(`Error processing movie ${movie.movieId}:`, error);
            gradients[parseInt(movie.movieId)] = getGradientByMovieId(
              parseInt(movie.movieId)
            );
          }
        }

        setMovieGradients(gradients);
      };

      extractColors();
    }
  }, [upComingMovies]);

  return (
    <>
      <div className={`swiper ${styles.swiper} unSelect`}>
        <div className="swiper-wrapper">
          {movieDetails &&
            movieDetails.map((movie) => (
              <div
                key={movie.movieId}
                className={`swiper-slide ${styles.swiperSlide}`}
              >
                <div
                  style={{
                    background:
                      movieGradients[parseInt(movie.movieId)] ||
                      getGradientByMovieId(parseInt(movie.movieId)),
                    display: "flex",
                    width: "100%",
                    height: "100%",
                    alignItems: "center",
                    minHeight: "600px",
                    transition: "background 0.5s ease",
                  }}
                >
                  {/* Poster Section */}
                  <div
                    style={{
                      width: "40%",
                      maxHeight: "600px",
                      display: "flex",
                      alignItems: "center",
                      justifyContent: "center",
                      padding: "40px 20px",
                    }}
                  >
                    <img
                      src={movie.posterUrl}
                      alt={movie.title}
                      style={{
                        height: "100%",
                        maxHeight: "520px",
                        width: "auto",
                        maxWidth: "100%",
                        objectFit: "contain",
                        borderRadius: "12px",
                        boxShadow: "0 20px 40px rgba(0,0,0,0.4)",
                        transition: "transform 0.3s ease",
                      }}
                      onMouseEnter={(e) => {
                        e.currentTarget.style.transform = "scale(1.05)";
                      }}
                      onMouseLeave={(e) => {
                        e.currentTarget.style.transform = "scale(1)";
                      }}
                    />
                  </div>

                  {/* Content Section */}
                  <div
                    style={{
                      width: "60%",
                      padding: "40px",
                      color: "white",
                      display: "flex",
                      flexDirection: "column",
                      justifyContent: "center",
                      height: "100%",
                    }}
                  >
                    {/* Title */}
                    <h1
                      style={{
                        fontSize: "2.5rem",
                        fontWeight: "bold",
                        marginBottom: "16px",
                        textShadow: "2px 2px 4px rgba(0,0,0,0.5)",
                        lineHeight: "1.2",
                      }}
                    >
                      {movie.title}
                    </h1>

                    {/* Movie Info Row */}
                    <div
                      style={{
                        display: "flex",
                        alignItems: "center",
                        gap: "20px",
                        marginBottom: "16px",
                        flexWrap: "wrap",
                      }}
                    >
                      <span
                        style={{
                          fontSize: "1rem",
                          color: "#e0e0e0",
                          fontWeight: "500",
                        }}
                      >
                        📅{" "}
                        {new Date(movie.releaseDate).toLocaleDateString(
                          "vi-VN"
                        )}
                      </span>
                      <span
                        style={{
                          fontSize: "1rem",
                          color: "#e0e0e0",
                          fontWeight: "500",
                        }}
                      >
                        ⏱️ {movie.runningTime}
                      </span>
                      <span
                        style={{
                          fontSize: "1rem",
                          color: "#e0e0e0",
                          fontWeight: "500",
                        }}
                      >
                        🎬 {movie.director}
                      </span>
                    </div>

                    {/* Genres Tags */}
                    <div
                      style={{
                        display: "flex",
                        flexWrap: "wrap",
                        gap: "8px",
                        marginBottom: "16px",
                      }}
                    >
                      {movie.genres.map((genre, index) => (
                        <button
                          key={index}
                          style={{
                            background: "rgba(255,255,255,0.15)",
                            color: "white",
                            padding: "6px 12px",
                            borderRadius: "16px",
                            fontSize: "0.85rem",
                            fontWeight: "500",
                            border: "1px solid rgba(255,255,255,0.3)",
                            cursor: "pointer",
                            transition: "all 0.3s ease",
                            backdropFilter: "blur(10px)",
                          }}
                          onMouseEnter={(e) => {
                            e.currentTarget.style.background =
                              "rgba(255,255,255,0.25)";
                            e.currentTarget.style.transform =
                              "translateY(-1px)";
                          }}
                          onMouseLeave={(e) => {
                            e.currentTarget.style.background =
                              "rgba(255,255,255,0.15)";
                            e.currentTarget.style.transform = "translateY(0)";
                          }}
                        >
                          {genre}
                        </button>
                      ))}
                    </div>

                    {/* Actors Tags */}
                    <div
                      style={{
                        display: "flex",
                        flexWrap: "wrap",
                        gap: "8px",
                        marginBottom: "20px",
                      }}
                    >
                      {movie.actors.slice(0, 4).map((actor, index) => (
                        <button
                          key={index}
                          style={{
                            background: "rgba(255,215,0,0.2)",
                            color: "#ffd700",
                            padding: "6px 12px",
                            borderRadius: "16px",
                            fontSize: "0.85rem",
                            fontWeight: "500",
                            border: "1px solid rgba(255,215,0,0.4)",
                            cursor: "pointer",
                            transition: "all 0.3s ease",
                            backdropFilter: "blur(10px)",
                          }}
                          onMouseEnter={(e) => {
                            e.currentTarget.style.background =
                              "rgba(255,215,0,0.3)";
                            e.currentTarget.style.transform =
                              "translateY(-1px)";
                          }}
                          onMouseLeave={(e) => {
                            e.currentTarget.style.background =
                              "rgba(255,215,0,0.2)";
                            e.currentTarget.style.transform = "translateY(0)";
                          }}
                        >
                          ⭐ {actor}
                        </button>
                      ))}
                      {movie.actors.length > 4 && (
                        <span
                          style={{
                            color: "#ffd700",
                            fontSize: "0.85rem",
                            padding: "6px 8px",
                            fontStyle: "italic",
                          }}
                        >
                          +{movie.actors.length - 4} khác
                        </span>
                      )}
                    </div>

                    {/* Description */}
                    <p
                      style={{
                        fontSize: "1rem",
                        lineHeight: "1.6",
                        color: "rgba(255,255,255,0.85)",
                        marginBottom: "20px",
                        maxWidth: "90%",
                        textShadow: "1px 1px 2px rgba(0,0,0,0.3)",
                      }}
                    >
                      {movie.description.length > 150
                        ? `${movie.description.substring(0, 150)}...`
                        : movie.description}
                    </p>

                    {/* Rating and Age Rating */}
                    <div
                      style={{
                        display: "flex",
                        alignItems: "center",
                        gap: "20px",
                        marginBottom: "30px",
                      }}
                    >
                      <span
                        style={{
                          background: "rgba(255,255,255,0.2)",
                          color: "white",
                          padding: "6px 14px",
                          borderRadius: "20px",
                          fontSize: "0.9rem",
                          fontWeight: "600",
                          backdropFilter: "blur(10px)",
                          border: "1px solid rgba(255,255,255,0.3)",
                        }}
                      >
                        {movie.ageRating}
                      </span>
                      <span
                        style={{
                          fontSize: "1.1rem",
                          fontWeight: "600",
                          color: "#ffd700",
                          textShadow: "1px 1px 2px rgba(0,0,0,0.3)",
                        }}
                      >
                        ⭐ {movie.rating}/10
                      </span>
                    </div>

                    {/* Action Buttons */}
                    <div
                      style={{
                        display: "flex",
                        gap: "16px",
                        marginTop: "20px",
                      }}
                    >
                      <button
                        style={{
                          display: "flex",
                          alignItems: "center",
                          gap: "8px",
                          padding: "12px 24px",
                          border: "2px solid rgba(255,255,255,0.4)",
                          borderRadius: "8px",
                          background: "rgba(255,255,255,0.1)",
                          color: "white",
                          fontSize: "1rem",
                          fontWeight: "600",
                          cursor: "pointer",
                          backdropFilter: "blur(10px)",
                          transition: "all 0.3s ease",
                          textShadow: "1px 1px 2px rgba(0,0,0,0.3)",
                        }}
                        onMouseEnter={(e) => {
                          e.currentTarget.style.background =
                            "rgba(255,255,255,0.2)";
                          e.currentTarget.style.transform = "translateY(-2px)";
                        }}
                        onMouseLeave={(e) => {
                          e.currentTarget.style.background =
                            "rgba(255,255,255,0.1)";
                          e.currentTarget.style.transform = "translateY(0)";
                        }}
                        onClick={() => window.open(movie.trailerUrl, '_blank')}
                      >
                        🎬 Xem Trailer
                      </button>
                      <button
                        style={{
                          display: "flex",
                          alignItems: "center",
                          gap: "8px",
                          padding: "12px 24px",
                          border: "2px solid #ff6b6b",
                          borderRadius: "8px",
                          background: "#ff6b6b",
                          color: "white",
                          fontSize: "1rem",
                          fontWeight: "600",
                          cursor: "pointer",
                          transition: "all 0.3s ease",
                          textShadow: "1px 1px 2px rgba(0,0,0,0.3)",
                        }}
                        onMouseEnter={(e) => {
                          e.currentTarget.style.background = "#ff5252";
                          e.currentTarget.style.transform = "translateY(-2px)";
                          e.currentTarget.style.boxShadow =
                            "0 8px 20px rgba(255,107,107,0.4)";
                        }}
                        onMouseLeave={(e) => {
                          e.currentTarget.style.background = "#ff6b6b";
                          e.currentTarget.style.transform = "translateY(0)";
                          e.currentTarget.style.boxShadow = "none";
                        }}
                        onClick={() => navigate(`/movie/${movie.movieId}`)}
                      >
                        🎟️ Đặt vé ngay
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            ))}
        </div>
      </div>
    </>
  );
};

interface SidebarProps {
  movies: ShortMovieDataResponse;
  currentMovieId?: string;
}

export const Sidebar: React.FC<SidebarProps> = ({ movies, currentMovieId }) => {
  const filteredMovies = movies.movies.filter(
    (movie) => movie.movieId !== currentMovieId
  );

  const shuffled = [...filteredMovies].sort(() => Math.random() - 0.5);
  const selectedMovies = shuffled.slice(0, 2);
  const navigate = useNavigate();
  return (
    <aside className={styles.sidebar}>
      <h3 className={styles.sidebarTitle}>Phim Đang Chiếu</h3>
      <div className={styles.movieList}>
        {selectedMovies.map((movie) => (
          <div
            key={movie.movieId}
            className={styles.movieCard}
            onClick={() => navigate(`/movie/${movie.movieId}`)}
          >
            <div className={styles.ageRatingBadge} style={{ scale: "0.6" }}>
              {movie.ageRating}
            </div>
            <div className={styles.rating}>
              <Star className={styles.starIcon} />
              <span className={styles.ratingText}>{movie.rating}</span>
            </div>

            <img
              src={movie.posterUrl}
              alt={movie.title}
              className={styles.moviePoster}
            />

            <div className={styles.movieDetails}>
              <h4 className={styles.movieTitle}>{movie.title}</h4>
              <div className={styles.movieMeta}></div>

              <div
                className={styles.showtimeContainer}
                style={{ display: "flex", gap: "5px" }}
              >
                {movie.showtimes
                  .map((showtime) => new Date(showtime))
                  .filter((date) => {
                    const now = new Date();

                    const isToday =
                      date.getDate() === now.getDate() &&
                      date.getMonth() === now.getMonth() &&
                      date.getFullYear() === now.getFullYear();

                    const isFuture = date.getTime() >= now.getTime();
                    return isToday && isFuture;
                  })
                  .map((date, index) => {
                    const hour = date.getHours().toString().padStart(2, "0");
                    const minute = date
                      .getMinutes()
                      .toString()
                      .padStart(2, "0");
                    const timeString = `${hour}:${minute}`;

                    return (
                      <button key={index} className={styles.timeButton}>
                        <ClockCircleOutlined className={styles.clockIcon} />
                        {timeString}
                      </button>
                    );
                  })}
              </div>
            </div>
          </div>
        ))}
      </div>
    </aside>
  );
};
