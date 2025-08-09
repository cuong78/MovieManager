package com.group5.movietheater.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CinemaRoomResponse {
    private Long id;
    private String roomName;
    private String screenType;
    private String seatHang;
    private String seatCot;
    private String totalSeats;
    private String totalNormalSeats;
    private String totalVipSeats;
    private boolean deleted;
}
