package com.group5.movietheater.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.group5.movietheater.enums.MovieVersion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchMovieResponse {
    private Long movieId;
    private String title;
    private List<String> actors;
    private List<String> genres;
    private LocalDate releaseDate;
    private String productionCompany;
    private String runningTime;
    private MovieVersion version;
    private Double rating;
    private String posterUrl;
    private List<LocalDateTime> showtimes;
}
