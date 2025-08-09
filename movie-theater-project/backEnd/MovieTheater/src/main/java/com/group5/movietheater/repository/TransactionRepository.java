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
import com.group5.movietheater.entity.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>, TransactionRepositoryCustom {

    List<Transaction> findAllByOrderByTransactionDateDesc();

    List<Transaction> findByMovieIdOrderByTransactionDateDesc(Long movieId);

    List<Transaction> findByUserIdOrderByTransactionDateDesc(Long userId);

    List<Transaction> findByUserIdAndMovieIdOrderByTransactionDateDesc(Long userId, Long movieId);

    List<Transaction>
            findByBookingTicketsShowtimeDetailShowtimeCinemaRoomCinemaRoomIdAndTransactionDateBetweenOrderByTransactionDateDesc(
                    Long roomId, LocalDateTime startOfDay, LocalDateTime endOfDay);

    Page<Transaction> findAllByOrderByTransactionDateDesc(Pageable pageable);

    @Query(value = """
        SELECT t.* FROM transaction t
        JOIN booking b ON b.booking_id = t.booking_id
        JOIN users u ON u.user_id = b.user_id
        WHERE u.email ILIKE :email
        AND (:status IS NULL OR t.status ILIKE :status)
        AND (CAST(:fromDate AS TIMESTAMP) IS NULL OR t.transaction_date >= CAST(:fromDate AS TIMESTAMP))
        AND (CAST(:toDate AS TIMESTAMP) IS NULL OR t.transaction_date <= CAST(:toDate AS TIMESTAMP))
        ORDER BY t.transaction_date DESC
        """,
        countQuery = """
        SELECT COUNT(*) FROM transaction t
        JOIN booking b ON b.booking_id = t.booking_id
        JOIN users u ON u.user_id = b.user_id
        WHERE u.email ILIKE :email
        AND (:status IS NULL OR t.status ILIKE :status)
        AND (CAST(:fromDate AS TIMESTAMP) IS NULL OR t.transaction_date >= CAST(:fromDate AS TIMESTAMP))
        AND (CAST(:toDate AS TIMESTAMP) IS NULL OR t.transaction_date <= CAST(:toDate AS TIMESTAMP))
        """,
        nativeQuery = true)
    Page<Transaction> findCustomerTransactions(
            @Param("email") String email,
            @Param("status") String status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable);

    Optional<Transaction> findByBooking(Booking booking);
}
