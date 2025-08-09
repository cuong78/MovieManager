package com.group5.movietheater.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftInfoResponse {
    private Long scheduleId;
    private String shiftName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDate workDate;
    private int registeredEmployees;
    private boolean isFull;
    private String status; // "Full" or "Available"
}
