package com.group5.movietheater.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

import com.group5.movietheater.enums.SeatStatus;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShowTimeDetailSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long showTimeDetailSeatId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtimeDetail_id", nullable = false)
    private ShowtimeDetail showtimeDetail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SeatStatus seatStatus = SeatStatus.AVAILABLE;

    @Column(nullable = false)
    private BigDecimal price;
}
