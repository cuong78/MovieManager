package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.ShowtimeRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ShowtimeGeneratorService;
import com.group5.movietheater.service.ShowtimeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/showtimes")
@SecurityRequirement(name = "api")
@Tag(name = "Showtime Management", description = "APIs for managing showtimes")
@RequiredArgsConstructor
public class ShowtimeController {

    // Constant to avoid duplicate literals
    private static final String PERM_SHOWTIME_MANAGE = "hasAnyAuthority('SHOWTIME_MANAGE')";

    private final ShowtimeService showtimeService;

    private final ShowtimeGeneratorService showtimeGeneratorService;

    @PostMapping
    @Operation(summary = "Create a new showtime")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> createShowtime(@RequestBody @Valid ShowtimeRequest request) {
        return ResponseEntity.ok(showtimeService.createShowtime(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get showtime by ID")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getShowtime(@PathVariable Long id) {
        return ResponseEntity.ok(showtimeService.getShowtimeById(id));
    }

    @GetMapping
    @Operation(summary = "Get all showtimes")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getAllShowtimes() {
        return ResponseEntity.ok(showtimeService.getAllShowtimes());
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get showtimes by movie ID")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getShowtimesByMovieId(@PathVariable Long movieId) {
        return ResponseEntity.ok(showtimeService.getShowtimesByMovieId(movieId));
    }

    @GetMapping("/cinema-room/{cinemaRoomId}")
    @Operation(summary = "Get showtimes by cinema room ID")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getShowtimesByCinemaRoomId(@PathVariable Long cinemaRoomId) {
        return ResponseEntity.ok(showtimeService.getShowtimesByCinemaRoomId(cinemaRoomId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete showtime")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> deleteShowtime(@PathVariable Long id) {
        return ResponseEntity.ok(showtimeService.deleteShowtime(id));
    }
}
