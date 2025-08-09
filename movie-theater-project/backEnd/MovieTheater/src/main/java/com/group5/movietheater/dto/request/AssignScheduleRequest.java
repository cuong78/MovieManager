package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.Data;

@Data
public class AssignScheduleRequest {
    private Long userId;
    private Long scheduleId;
    private LocalDate workDate;
}
