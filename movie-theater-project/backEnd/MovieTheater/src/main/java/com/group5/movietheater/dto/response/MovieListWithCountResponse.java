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
public class MovieListWithCountResponse {
    private List<MovieListResponse> movies;
    private long movieCount;
}
