package com.group5.movietheater.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.*;

import com.group5.movietheater.enums.MovieVersion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieRequest {
    @NotBlank(message = "Title must not be blank")
    private String title;

    @NotNull(message = "Release date must not be null")
    private LocalDate releaseDate;

    @NotBlank(message = "Production company must not be blank")
    private String productionCompany;

    @NotBlank(message = "Running time must not be blank")
    private String runningTime;

    @NotNull(message = "Movie version must not be null")
    private MovieVersion version;

    @NotBlank(message = "Director must not be blank")
    private String director;

    @NotEmpty(message = "Actors must not be empty")
    @Size(min = 1, message = "At least one actor is required")
    private List<String> actors;

    @NotEmpty(message = "Genres must not be empty")
    private List<String> genres;

    @NotBlank(message = "Trailer URL must not be blank")
    private String trailerUrl;

    @NotBlank(message = "Description must not be blank")
    private String description;

    @NotBlank(message = "Age rating must not be blank")
    @Pattern(
            regexp = "G|PG|PG-13|R|NC-17|T18",
            message = "Invalid age rating. Must be one of: G, PG, PG-13, R, NC-17, T18")
    private String ageRating;

    @NotBlank(message = "Poster must not be blank")
    private String posterUrl;

    @NotNull(message = "Purchase price must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Purchase price must be a positive number")
    private BigDecimal purchasePrice;

    @NotNull(message = "Purchase date must not be null")
    @PastOrPresent(message = "Purchase date must be in the past or today")
    private LocalDate purchaseDate;

    @NotNull(message = "Rating must not be null")
    @Min(value = 0, message = "Rating must be at least 0")
    @Max(value = 10, message = "Rating must be at most 10")
    private Double rating;
}
