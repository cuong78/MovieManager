package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShowtimeDetailResponse {
    private Long showtimeDetailId;
    private Long showtimeId;
    private Long cinemaRoomId;
    private Long movieId;
    private BigDecimal basePrice;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer availableSeats;
    private String movieTitle;
    private String roomName;
}
