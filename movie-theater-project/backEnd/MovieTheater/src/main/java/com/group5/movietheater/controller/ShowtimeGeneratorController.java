package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.ShowtimeGeneratorRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.ShowtimeGeneratorService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/showtimes")
@RequiredArgsConstructor
@SecurityRequirement(name = "api")
@Tag(name = "Showtime Generator", description = "APIs for generating showtimes automatically")
public class ShowtimeGeneratorController {

    private final ShowtimeGeneratorService showtimeGeneratorService;

    @PostMapping("/generate")
    @PreAuthorize("hasAnyAuthority('SHOWTIME_MANAGE')")
    public ResponseEntity<ResponseObject> generateShowtimes(@Valid @RequestBody ShowtimeGeneratorRequest request) {
        ResponseObject response = showtimeGeneratorService.generateShowtimes(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
