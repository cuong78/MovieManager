package com.group5.movietheater.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotNull;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Showtime;
import com.group5.movietheater.entity.ShowtimeDetail;

@Repository
public interface ShowtimeDetailRepository extends JpaRepository<ShowtimeDetail, Long> {

    @Query("SELECT sd FROM ShowtimeDetail sd " + "JOIN sd.showtime s "
            + "WHERE s.cinemaRoom.cinemaRoomId = :roomId "
            + "AND sd.startTime > :currentTime")
    List<ShowtimeDetail> findFutureShowtimeDetailsByCinemaRoomId(
            @Param("roomId") Long roomId, @Param("currentTime") LocalDateTime currentTime);

    List<ShowtimeDetail> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT sd FROM ShowtimeDetail sd " + "WHERE sd.showtime.cinemaRoom.cinemaRoomId = :roomId "
            + "AND sd.startTime < :endTime "
            + "AND sd.endTime > :startTime")
    List<ShowtimeDetail> findOverlappingShowtimes(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    List<ShowtimeDetail> findByEndTimeBefore(LocalDateTime endTime);

    List<ShowtimeDetail> findByShowtime_Movie_MovieIdAndDeletedFalse(Long movieId);

    List<ShowtimeDetail> findByDeletedFalse();

    List<ShowtimeDetail> findByShowtimeMovieMovieIdAndDeletedFalse(Long movieId);

    List<ShowtimeDetail> findByShowtimeCinemaRoomCinemaRoomIdAndDeletedFalse(Long cinemaRoomId);

    @Query("SELECT COUNT(sd) FROM ShowtimeDetail sd " + "JOIN sd.showtime s "
            + "WHERE s.movie.movieId = :movieId "
            + "AND DATE(sd.startTime) IN :dates "
            + "AND sd.deleted = false")
    int countByMovieIdAndDates(@Param("movieId") Long movieId, @Param("dates") List<LocalDate> dates);

    List<ShowtimeDetail> findByDeletedFalseAndStartTimeBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);

    List<ShowtimeDetail> findByShowtimeCinemaRoomCinemaRoomIdAndStartTimeBetweenAndDeletedFalse(
            Long cinemaRoomId, LocalDateTime startOfDay, LocalDateTime endOfDay);

    boolean existsByShowtimeAndStartTimeAndEndTime(Showtime showtime, LocalDateTime startTime, LocalDateTime endTime);

    @Query("SELECT COUNT(sd) FROM ShowtimeDetail sd " + "JOIN sd.showtime s "
            + "WHERE s.movie.movieId IN :movieIds "
            + "AND sd.startTime >= :startDate "
            + "AND sd.startTime < :endDate "
            + "AND sd.deleted = false")
    long countByMovieIdsAndDates(
            @Param("movieIds") List<Long> movieIds,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT sd FROM ShowtimeDetail sd " + "WHERE sd.showtime.cinemaRoom.cinemaRoomId = :roomId "
            + "AND ((:startTime < sd.endTime AND :endTime > sd.startTime) OR "
            + "(:startTime BETWEEN sd.startTime AND sd.endTime) OR "
            + "(:endTime BETWEEN sd.startTime AND sd.endTime))")
    List<ShowtimeDetail> findOverlappingShowtimesWithBuffer(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    boolean existsByShowtimeMovieMovieIdAndStartTimeAndEndTimeAndDeletedFalse(
            Long movieId, @NotNull(message = "Start time is required") LocalDateTime startTime, LocalDateTime endTime);
}
