package com.group5.movietheater.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class SalaryResponse {
    private String employeeId;
    private String fullName;
    private int totalShifts;
    private double totalHours;
    private double salary;
}
