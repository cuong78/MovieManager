package com.group5.movietheater.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MovieFeedbackSummaryResponse {
    private Long movieId;
    private String movieTitle;
    private double averageRating;
    private long totalFeedbacks;
}
