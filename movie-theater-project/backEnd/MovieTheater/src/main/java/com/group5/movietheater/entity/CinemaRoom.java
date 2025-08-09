package com.group5.movietheater.entity;

import java.util.List;

import jakarta.persistence.*;

import com.group5.movietheater.enums.ScreenType;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class CinemaRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cinemaRoomId;

    @Column(nullable = false, unique = true)
    private String roomName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScreenType screenType;

    @Column(nullable = false)
    private String seatHang;

    @Column(nullable = false)
    private String seatCot;

    @OneToMany(mappedBy = "cinemaRoom", cascade = CascadeType.ALL)
    private List<Seat> seats;

    @OneToMany(mappedBy = "cinemaRoom", cascade = CascadeType.ALL)
    private List<Showtime> showTimes;

    @Column(nullable = false)
    private boolean deleted = false;
}
