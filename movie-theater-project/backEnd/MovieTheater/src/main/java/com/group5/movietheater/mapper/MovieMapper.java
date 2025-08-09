package com.group5.movietheater.mapper;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.*;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.enums.MovieVersion;

@Component
public class MovieMapper {

    public MovieResponse toMovieResponse(Movie movie) {
        return MovieResponse.builder()
                .movieId(movie.getMovieId())
                .title(movie.getTitle())
                .releaseDate(movie.getReleaseDate())
                .productionCompany(movie.getProductionCompany())
                .runningTime(movie.getRunningTime())
                .version(safeMapVersion(movie))
                .director(movie.getDirector())
                .actors(mapActors(movie))
                .genres(mapGenres(movie))
                .trailerUrl(movie.getTrailerUrl())
                .description(movie.getDescription())
                .ageRating(movie.getAgeRating())
                .posterUrl(movie.getPosterUrl())
                .rating(safeGetRating(movie))
                .purchaseDate(movie.getPurchaseDate())
                .purchasePrice(movie.getPurchasePrice())
                .build();
    }

    public MovieDetailResponse toMovieDetailResponse(Movie movie) {
        return MovieDetailResponse.builder()
                .movieId(movie.getMovieId())
                .title(movie.getTitle())
                .releaseDate(movie.getReleaseDate())
                .productionCompany(movie.getProductionCompany())
                .runningTime(movie.getRunningTime())
                .version(safeGetVersionValue(movie))
                .director(movie.getDirector())
                .actors(mapActors(movie))
                .genres(mapGenres(movie))
                .trailerUrl(movie.getTrailerUrl())
                .description(movie.getDescription())
                .ageRating(movie.getAgeRating())
                .posterUrl(movie.getPosterUrl())
                .purchaseDate(movie.getPurchaseDate())
                .purchasePrice(movie.getPurchasePrice())
                .rating(safeGetRating(movie))
                .build();
    }

    public MovieListResponse toMovieListResponse(Movie movie) {
        return MovieListResponse.builder()
                .movieId(movie.getMovieId())
                .title(movie.getTitle())
                .actors(mapActors(movie))
                .genres(mapGenres(movie))
                .releaseDate(movie.getReleaseDate())
                .productionCompany(movie.getProductionCompany())
                .runningTime(movie.getRunningTime())
                .version(movie.getVersion())
                .posterUrl(movie.getPosterUrl())
                .rating(safeGetRating(movie))
                .purchasePrice(movie.getPurchasePrice())
                .purchaseDate(movie.getPurchaseDate())
                .trailerUrl(movie.getTrailerUrl())
                .build();
    }

    public UpcomingMovieResponse toUpcomingMovieResponse(Movie movie, List<LocalDateTime> showtimes) {
        return UpcomingMovieResponse.builder()
                .movieId(movie.getMovieId())
                .title(movie.getTitle())
                .posterUrl(movie.getPosterUrl())
                .ageRating(movie.getAgeRating())
                .rating(safeGetRating(movie))
                .showtimes(safeGetShowtimes(showtimes))
                .build();
    }

    public SearchMovieResponse toSearchMovieResponse(Movie movie, List<LocalDateTime> showtimes) {
        return SearchMovieResponse.builder()
                .movieId(movie.getMovieId())
                .title(movie.getTitle())
                .actors(mapActors(movie))
                .genres(mapGenres(movie))
                .releaseDate(movie.getReleaseDate())
                .productionCompany(movie.getProductionCompany())
                .runningTime(movie.getRunningTime())
                .version(movie.getVersion())
                .rating(safeGetRating(movie))
                .posterUrl(movie.getPosterUrl())
                .showtimes(safeGetShowtimes(showtimes))
                .build();
    }

    private List<String> mapActors(Movie movie) {
        return Optional.ofNullable(movie.getMovieActors()).orElse(Collections.emptyList()).stream()
                .map(movieActor -> movieActor.getActor().getActorName())
                .collect(Collectors.toList());
    }

    private List<String> mapGenres(Movie movie) {
        return Optional.ofNullable(movie.getMovieGenres()).orElse(Collections.emptyList()).stream()
                .map(movieGenre -> movieGenre.getGenre().getGenre())
                .collect(Collectors.toList());
    }

    private Double safeGetRating(Movie movie) {
        return Optional.ofNullable(movie.getRating()).orElse(0.0);
    }

    private String safeMapVersion(Movie movie) {
        return Optional.ofNullable(movie.getVersion()).map(Enum::name).orElse(null);
    }

    private String safeGetVersionValue(Movie movie) {
        return Optional.ofNullable(movie.getVersion())
                .map(MovieVersion::getValue)
                .orElse(null);
    }

    private List<LocalDateTime> safeGetShowtimes(List<LocalDateTime> showtimes) {
        return showtimes != null ? showtimes : Collections.emptyList();
    }
}
