package com.group5.movietheater.repository;

import java.util.List;
import java.util.Optional;

import jakarta.validation.constraints.NotNull;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.Showtime;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    List<Showtime> findByDeletedFalse();

    List<Showtime> findByMovieMovieIdAndDeletedFalse(Long movieId);

    List<Showtime> findByCinemaRoomCinemaRoomIdAndDeletedFalse(Long cinemaRoomId);

    boolean existsByMovieMovieIdAndCinemaRoomCinemaRoomIdAndDeletedFalse(
            @NotNull(message = "Movie ID is required") Long movieId,
            @NotNull(message = "Cinema room ID is required") Long cinemaRoomId);

    @Query("SELECT s FROM Showtime s WHERE s.movie = :movie AND s.cinemaRoom = :room AND s.deleted = false")
    Optional<Showtime> findByMovieAndCinemaRoomAndDeletedFalse(
            @Param("movie") Movie movie, @Param("room") CinemaRoom room);
}
