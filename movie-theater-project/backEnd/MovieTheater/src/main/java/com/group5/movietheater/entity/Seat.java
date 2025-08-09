package com.group5.movietheater.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import com.group5.movietheater.enums.SeatType;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cinema_room_id", nullable = false)
    private CinemaRoom cinemaRoom;

    @Column(nullable = false)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType type;

    @OneToMany(mappedBy = "seat", cascade = CascadeType.ALL)
    private List<ShowTimeDetailSeat> showTimeDetailSeats = new ArrayList<>();

    @OneToMany(mappedBy = "seat", cascade = CascadeType.ALL)
    private List<Ticket> tickets = new ArrayList<>();
}
