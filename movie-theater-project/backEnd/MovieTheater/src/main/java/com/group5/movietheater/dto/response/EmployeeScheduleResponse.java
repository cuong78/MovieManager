package com.group5.movietheater.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeeScheduleResponse {
    private Long scheduleId;
    private String shiftName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDate workDate;
    private String username;
    private String fullName;
}
