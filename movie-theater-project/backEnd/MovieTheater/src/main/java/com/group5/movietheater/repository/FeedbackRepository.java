package com.group5.movietheater.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse;
import com.group5.movietheater.entity.Feedback;
import com.group5.movietheater.entity.User;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END "
            + "FROM Feedback f WHERE f.booking.bookingId = :bookingId")
    boolean existsByBookingId(@Param("bookingId") String bookingId);

    Page<Feedback> findByMovie_MovieIdAndHiddenFalse(Long movieId, Pageable pageable);

    boolean existsByBookingBookingId(String bookingId);

    Page<Feedback> findByUser(User user, Pageable pageable);

    Page<Feedback> findByMovie_MovieIdAndRatingAndHiddenFalse(Long movieId, int rating, Pageable pageable);

    @Query("SELECT new com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse("
            + "f.movie.movieId, f.movie.title, AVG(f.rating), COUNT(f)) "
            + "FROM Feedback f "
            + "WHERE f.hidden = false "
            + "GROUP BY f.movie.movieId, f.movie.title")
    List<MovieFeedbackSummaryResponse> findAllMovieFeedbackSummaries();

    @Query("SELECT new com.group5.movietheater.dto.response.MovieFeedbackSummaryResponse("
            + "f.movie.movieId, f.movie.title, AVG(f.rating), COUNT(f)) "
            + "FROM Feedback f "
            + "WHERE f.hidden = false AND f.movie.title LIKE %:keyword% "
            + "GROUP BY f.movie.movieId, f.movie.title")
    List<MovieFeedbackSummaryResponse> findMovieFeedbackSummariesByKeyword(@Param("keyword") String keyword);

    Page<Feedback> findByMovie_MovieIdAndRatingAndCreatedAtBetween(
            Long movieId, int rating, LocalDateTime from, LocalDateTime to, Pageable pageable);

    Page<Feedback> findByMovie_MovieIdAndRatingAndCreatedAtBetweenAndHiddenFalse(
            Long movieId, int rating, LocalDateTime from, LocalDateTime to, Pageable pageable);

    Page<Feedback> findByMovie_MovieIdAndCreatedAtBetween(
            Long movieId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    Page<Feedback> findByMovie_MovieIdAndCreatedAtBetweenAndHiddenFalse(
            Long movieId, LocalDateTime from, LocalDateTime to, Pageable pageable);
}
