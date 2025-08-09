package com.group5.movietheater.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShowtimeGeneratorRequest {
    @NotEmpty(message = "Movie IDs cannot be empty")
    private List<Long> movieIds;

    @NotEmpty(message = "Dates cannot be empty")
    private List<LocalDate> dates;

    @Positive(message = "Base price must be positive")
    private BigDecimal basePrice;
}
