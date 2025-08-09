package com.group5.movietheater.dto.response;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SeatDetailResponse {
    private Long seatId;
    private Long showtimeDetailSeatId; // Thêm ID mapping
    private String seatNumber;
    private String type;
    private String status;
    private BigDecimal price;
}
