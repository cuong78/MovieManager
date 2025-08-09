package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieResponse {
    private Long movieId;
    private String title;
    private LocalDate releaseDate;
    private String productionCompany;
    private String runningTime;
    private String version;
    private String director;
    private List<String> actors;
    private List<String> genres;
    private String trailerUrl;
    private String description;
    private String ageRating;
    private String posterUrl;
    private Double rating;
    private BigDecimal purchasePrice;
    private LocalDate purchaseDate;
    private boolean deleted;
}
