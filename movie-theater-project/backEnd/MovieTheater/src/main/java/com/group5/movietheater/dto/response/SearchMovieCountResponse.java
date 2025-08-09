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
public class SearchMovieCountResponse {
    private List<SearchMovieResponse> movies;
    private long movieCount;
}
