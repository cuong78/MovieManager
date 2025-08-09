package com.group5.movietheater.dto.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MoviePriority {
    private Long movieId;
    private String title;
    private boolean isTrending;
    private int successfulBookings;
    private double priorityScore;
    private int recommendedShowtimes;
    private boolean preferGoldenHours;
}
