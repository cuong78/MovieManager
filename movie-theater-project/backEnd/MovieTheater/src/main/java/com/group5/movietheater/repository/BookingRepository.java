package com.group5.movietheater.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.enums.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

    @Query(
            "SELECT m, COUNT(b) FROM Movie m JOIN m.showtimes s JOIN s.showtimeDetails sd JOIN sd.tickets t JOIN t.booking b "
                    + "GROUP BY m ORDER BY COUNT(b) DESC")
    Page<Object[]> findMoviesWithBookingCountFromReleaseDate(Pageable pageable);

    Optional<Booking> findFirstByUserAndStatus(User user, BookingStatus status);

    @Query("SELECT COUNT(b) FROM Booking b " + "JOIN b.tickets t "
            + "JOIN t.showtimeDetail sd "
            + "JOIN sd.showtime s "
            + "WHERE s.movie.movieId = :movieId "
            + "AND b.status IN :statuses ")
    int countSuccessfulBookingsByMovieId(
            @Param("movieId") Long movieId, @Param("statuses") List<BookingStatus> statuses);

    List<Booking> findAllByUserEmailAndStatusIn(String email, List<BookingStatus> pending);

    List<Booking> findAllByStatusAndConfirmExpiryTimeBefore(BookingStatus bookingStatus, LocalDateTime now);

    List<Booking> findAllByStatusAndPaymentExpiryTimeBefore(BookingStatus bookingStatus, LocalDateTime now);

    List<Booking> findAllByUser(User user);

    List<Booking> findAllByBookingDateBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT b FROM Booking b WHERE b.status = :status AND "
            + "(b.user = :user OR b.createdBy = :createdBy OR b.confirmedBy = :confirmedBy) "
            + "ORDER BY b.bookingDate DESC")
    List<Booking> findByStatusAndUserOrCreatedByOrConfirmedByOrderByBookingDateDesc(
            @Param("status") BookingStatus status,
            @Param("user") User user,
            @Param("createdBy") Long createdBy,
            @Param("confirmedBy") Long confirmedBy,
            Pageable pageable);

    // Phương thức wrapper để tương thích với code cũ
    default Optional<Booking> findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
            BookingStatus status, User user, Long createdBy, Long confirmedBy) {
        Pageable pageable = Pageable.ofSize(1);
        List<Booking> results = findByStatusAndUserOrCreatedByOrConfirmedByOrderByBookingDateDesc(
                status, user, createdBy, confirmedBy, pageable);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Query("SELECT b FROM Booking b WHERE b.status IN :statuses " + "AND (b.user = :user OR b.createdBy = :createdBy) "
            + "ORDER BY b.bookingDate DESC")
    Optional<Booking> findFirstByStatusInAndUserOrCreatedByOrderByBookingDateDesc(
            @Param("statuses") List<BookingStatus> statuses,
            @Param("user") User user,
            @Param("createdBy") Long createdBy);

    List<Booking> findAllByBookingDateBetweenAndStatus(
            LocalDateTime startDate, LocalDateTime endDate, BookingStatus status);

    Optional<Booking> findFirstByUserAndStatusOrderByBookingDateDesc(User user, BookingStatus status);

    Optional<Booking> findTopByUserAndStatusOrderByBookingDateDesc(User user, BookingStatus status);

    List<Booking> findAllByStatusInAndBookingDateBefore(List<BookingStatus> pending, LocalDateTime fiveMinutesAgo);

    List<Booking> findByStatusInAndPromotionIsNotNullAndBookingDateBetween(
            List<BookingStatus> statuses, LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT s.movie FROM Booking b " + "JOIN b.tickets t "
            + "JOIN t.showtimeDetail sd "
            + "JOIN sd.showtime s "
            + "WHERE b.bookingId = :bookingId")
    Optional<Movie> findMovieByBookingId(@Param("bookingId") String bookingId);

    List<Booking> findByStatus(BookingStatus bookingStatus);

    @Query("SELECT b FROM Booking b WHERE b.bookingId LIKE CONCAT('%', :suffix)")
    Optional<Booking> findByBookingIdEndingWith(@Param("suffix") String suffix);
}
