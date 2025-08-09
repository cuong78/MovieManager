package com.group5.movietheater.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpcomingMovieListWithCountResponse {
    private List<UpcomingMovieResponse> movies;
    private long movieCount;
}
