package com.group5.movietheater.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Seat;
import com.group5.movietheater.entity.ShowTimeDetailSeat;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.enums.SeatStatus;

@Repository
public interface ShowTimeDetailSeatRepository extends JpaRepository<ShowTimeDetailSeat, Long> {
    Optional<ShowTimeDetailSeat> findByShowtimeDetailAndSeatId(ShowtimeDetail showtimeDetail, Long seatId);

    List<ShowTimeDetailSeat> findByShowtimeDetailShowtimeDetailId(Long showtimeDetailId);

    void deleteByShowtimeDetail(ShowtimeDetail showtimeDetail);

    List<ShowTimeDetailSeat> findByShowtimeDetailAndSeatStatus(ShowtimeDetail showtimeDetail, SeatStatus seatStatus);

    ShowTimeDetailSeat findByShowtimeDetailAndSeat(ShowtimeDetail showtimeDetail, Seat seat);
}
