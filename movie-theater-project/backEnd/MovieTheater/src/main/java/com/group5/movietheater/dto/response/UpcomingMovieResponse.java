package com.group5.movietheater.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpcomingMovieResponse {
    private Long movieId;
    private String title;
    private String posterUrl;
    private String ageRating;
    private Double rating;
    private List<LocalDateTime> showtimes;
}
