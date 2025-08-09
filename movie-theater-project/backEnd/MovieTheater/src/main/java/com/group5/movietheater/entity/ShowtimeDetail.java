package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShowtimeDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long showtimeDetailId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    @Column(nullable = false)
    private BigDecimal basePrice;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private Integer availableSeats;

    @OneToMany(mappedBy = "showtimeDetail", cascade = CascadeType.ALL)
    private List<Ticket> tickets = new ArrayList<>();

    @OneToMany(mappedBy = "showtimeDetail", cascade = CascadeType.ALL)
    private List<ShowTimeDetailSeat> showTimeDetailSeats = new ArrayList<>();

    @Column(nullable = false)
    private boolean deleted = false;
}
