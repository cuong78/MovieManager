package com.group5.movietheater.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomaticShowtimeRequest {
    @NotNull(message = "Movie IDs are required")
    private List<Long> movieIds;

    @NotNull(message = "Cinema room IDs are required")
    private List<Long> cinemaRoomIds;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Theater opening time is required")
    private LocalTime theaterOpeningTime;

    @NotNull(message = "Theater closing time is required")
    private LocalTime theaterClosingTime;

    @NotNull(message = "Room cleaning time in minutes is required")
    @Positive(message = "Room cleaning time must be positive")
    private Integer roomCleaningTimeMinutes;

    @NotNull(message = "Golden hour start time is required")
    private LocalTime goldenHourStartTime;

    @NotNull(message = "Golden hour end time is required")
    private LocalTime goldenHourEndTime;

    @NotNull(message = "Base price is required")
    @Positive(message = "Base price must be positive")
    private BigDecimal basePrice;
}
