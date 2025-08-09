package com.group5.movietheater.dto.response;

import java.util.List;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CinemaRoomDetailResponse {
    private Long id;
    private String roomName;
    private String screenType;
    private String seatHang;
    private String seatCot;

    private String totalSeats;
    private String totalNormalSeats;
    private String totalVipSeats;
    private String emptyNormalSeats;
    private String emptyVipSeats;

    private List<SeatDetailResponse> bookedSeats;
    private List<SeatDetailResponse> availableSeats;
    private boolean deleted;
}
