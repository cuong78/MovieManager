package com.group5.movietheater.dto.response;

import java.time.LocalDate;

import com.group5.movietheater.enums.LoyaltyProgramStatus;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoyaltyResponse {
    private Long id;
    private String programName;
    private String description;
    private LoyaltyProgramStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    // getters và setters
}
