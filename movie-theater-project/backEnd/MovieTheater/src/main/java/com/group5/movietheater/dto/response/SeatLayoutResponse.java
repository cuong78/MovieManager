package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.enums.SeatType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatLayoutResponse {
    private Long showtimeDetailId;
    private String movieTitle;
    private String cinemaRoomName;
    private String seatHang; // rows
    private String seatCot; // columns
    private List<SeatInfo> seats;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SeatInfo {
        private Long seatId;
        private Long showTimeDetailSeatId;
        private String seatNumber;
        private SeatType seatType;
        private SeatStatus seatStatus;
        private BigDecimal price;
    }
}
