package com.group5.movietheater.dto.response;

import java.time.LocalDate;
import java.util.List;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MovieShowtimeResponse {
    private LocalDate date;
    private List<TimeWithShowtimeId> showTimes;
}
