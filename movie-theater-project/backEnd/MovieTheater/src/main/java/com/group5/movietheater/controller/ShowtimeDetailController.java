package com.group5.movietheater.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.ShowtimeDetailRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ShowtimeDetailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/showtime-details")
@SecurityRequirement(name = "api")
@Tag(name = "Showtime Detail Management", description = "APIs for managing showtime details")
@RequiredArgsConstructor
public class ShowtimeDetailController {

    // Constant to avoid duplicate literals
    private static final String PERM_SHOWTIME_MANAGE = "hasAnyAuthority('SHOWTIME_MANAGE')";

    private final ShowtimeDetailService showtimeDetailService;

    @PostMapping("/{id}")
    @Operation(summary = "Create a new showtime detail")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> createShowtimeDetail(
            @RequestBody ShowtimeDetailRequest request, @PathVariable Long id) {
        return ResponseEntity.ok(showtimeDetailService.createShowtimeDetail(request, id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get showtime detail by ID")
    public ResponseEntity<ResponseObject> getShowtimeDetail(@PathVariable Long id) {
        return ResponseEntity.ok(showtimeDetailService.getShowtimeDetailById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete showtime detail")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> deleteShowtimeDetail(@PathVariable Long id) {
        return ResponseEntity.ok(showtimeDetailService.deleteShowtimeDetail(id));
    }

    @GetMapping("/{id}/seats")
    @Operation(summary = "Get all seats for a showtime detail")
    public ResponseEntity<ResponseObject> getSeatsForShowtimeDetail(@PathVariable Long id) {
        return ResponseEntity.ok(showtimeDetailService.getSeatsForShowtimeDetail(id));
    }

    @GetMapping
    @Operation(summary = "Get all showtime details")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getAllShowtimeDetails() {
        return ResponseEntity.ok(showtimeDetailService.getAllShowtimeDetails());
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get showtime details by movie ID")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getShowtimeDetailsByMovieId(@PathVariable Long movieId) {
        return ResponseEntity.ok(showtimeDetailService.getShowtimeDetailsByMovieId(movieId));
    }

    @GetMapping("/cinema-room/{cinemaRoomId}")
    @Operation(summary = "Get showtime details by cinema room ID")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getShowtimeDetailsByCinemaRoomId(@PathVariable Long cinemaRoomId) {
        return ResponseEntity.ok(showtimeDetailService.getShowtimeDetailsByCinemaRoomId(cinemaRoomId));
    }

    @GetMapping("/date/{date}")
    @Operation(summary = "Get showtime details by date")
    //    @PreAuthorize("hasAnyAuthority('SHOWTIME_DETAIL_MANAGE')")

    public ResponseEntity<ResponseObject> getShowtimeDetailsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(showtimeDetailService.getShowtimeDetailsByDate(date));
    }

    @GetMapping("/room/{cinemaRoomId}/date/{date}")
    @Operation(summary = "Get showtime details by cinema room and date")
    @PreAuthorize(PERM_SHOWTIME_MANAGE)
    public ResponseEntity<ResponseObject> getShowtimeDetailsByRoomAndDate(
            @PathVariable Long cinemaRoomId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(showtimeDetailService.getShowtimeDetailsByRoomAndDate(cinemaRoomId, date));
    }
}
