package com.group5.movietheater.dto.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieBookingCountResponse {
    private Long movieId;
    private String title;
    private LocalDate releaseDate;
    private String posterUrl;
    private Long bookingCount;
}
