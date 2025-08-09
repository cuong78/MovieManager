package com.group5.movietheater.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Data;

@Data
public class ShowtimeDetailRequest {

    @Positive(message = "Base price must be positive")
    private BigDecimal basePrice;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;
}
