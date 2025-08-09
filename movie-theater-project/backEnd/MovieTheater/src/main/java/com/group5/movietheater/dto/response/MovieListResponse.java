package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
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
public class MovieListResponse {
    private Long movieId;
    private String title;
    private List<String> actors;
    private List<String> genres;
    private LocalDate releaseDate;
    private String productionCompany;
    private String runningTime;
    private MovieVersion version;
    private String posterUrl;
    private Double rating;
    private BigDecimal purchasePrice;
    private LocalDate purchaseDate;
    private String trailerUrl;
}
