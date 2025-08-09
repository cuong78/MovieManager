package com.group5.movietheater.controller;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.MovieRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.MovieService;
import com.group5.movietheater.service.ShowtimeDetailService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@EnableMethodSecurity
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MovieController {

    // Constants to avoid duplicate literals
    private static final String PERM_MOVIE_MANAGE = "hasAnyAuthority('MOVIE_MANAGE')";
    private static final String API_SECURITY_REQUIREMENT = "api";

    private final MovieService movieService;
    private final ShowtimeDetailService showtimeDetailService;

    @PreAuthorize(PERM_MOVIE_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PostMapping("/movies")
    public ResponseEntity<ResponseObject> createMovie(@Valid @RequestBody(required = false) MovieRequest request) {
        ResponseObject response = movieService.createMovie(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize(PERM_MOVIE_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @PutMapping("/movies/{id}")
    public ResponseEntity<ResponseObject> updateMovie(
            @PathVariable Long id, @Valid @RequestBody(required = false) MovieRequest request) {
        ResponseObject updatedMovie = movieService.updateMovie(id, request);
        return ResponseEntity.ok(updatedMovie);
    }

    @PreAuthorize(PERM_MOVIE_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @DeleteMapping("/movies/{id}")
    public ResponseEntity<ResponseObject> deleteMovie(@PathVariable Long id) {
        ResponseObject response = movieService.deleteMovie(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PreAuthorize(PERM_MOVIE_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @GetMapping("/movies/getAll")
    public ResponseEntity<ResponseObject> getMovies(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(movieService.getAllMovies(page, size));
    }

    @GetMapping("/movies/detail/{id}")
    public ResponseEntity<ResponseObject> getMovieById(@PathVariable Long id) {
        ResponseObject response = movieService.getMovieDetailById(id);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/movies/upcomingMovies")
    public ResponseEntity<ResponseObject> getUpcomingMovies(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        ResponseObject response = movieService.getUpcomingMovies(page, size);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/movies/comingSoon")
    public ResponseEntity<ResponseObject> getMoviesWithoutShowtimes(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        ResponseObject response = movieService.getMoviesWithoutShowtimes(page, size);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @GetMapping("/movies/bookingCounts")
    public ResponseEntity<ResponseObject> getMoviesWithBookingCount(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        ResponseObject response = movieService.getMoviesWithBookingCount(page, size);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/movies/page-count")
    @PreAuthorize(PERM_MOVIE_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> getMoviePageCount(@RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(movieService.getMoviePageCount(size));
    }

    @GetMapping("/movies/search")
    public ResponseEntity<ResponseObject> searchMovies(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "UpComing") String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Set<String> roleNames = new HashSet<>();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {

            roleNames = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toSet());
        }
        if (roleNames.isEmpty()) {
            roleNames.add(PredefinedRole.NOTMEMBER_ROLE);
        }
        ResponseObject result = movieService.searchMovies(keyword.trim(), type, page, size, roleNames);
        return ResponseEntity.ok(result);
    }

    @PreAuthorize(PERM_MOVIE_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @GetMapping("/admin/movies/search")
    public ResponseEntity<ResponseObject> searchAllMoviesForAdmin(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        ResponseObject result = movieService.searchAllMoviesForAdmin(keyword.trim(), page, size);
        return ResponseEntity.ok(result);
    }

    @PreAuthorize(PERM_MOVIE_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    @GetMapping("/movies/dates")
    public ResponseEntity<ResponseObject> getUpcomingShowDates(@RequestParam Long movieId) {
        ResponseObject response = showtimeDetailService.getUpcomingShowDates(movieId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movies/showtimes")
    public ResponseEntity<ResponseObject> getShowtimesByMovieId(@RequestParam Long movieId) {
        ResponseObject response = showtimeDetailService.getShowtimeByMovieId(movieId);
        return ResponseEntity.ok(response);
    }
}
