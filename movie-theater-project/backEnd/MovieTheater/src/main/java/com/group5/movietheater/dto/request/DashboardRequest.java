package com.group5.movietheater.dto.request;

import java.time.LocalDate;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class DashboardRequest {
    private LocalDate startDate;
    private LocalDate endDate;
}
