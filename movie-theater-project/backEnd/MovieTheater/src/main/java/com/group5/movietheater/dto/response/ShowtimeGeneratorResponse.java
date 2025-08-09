package com.group5.movietheater.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShowtimeGeneratorResponse {
    private Map<LocalDate, Integer> showtimesPerDate = new HashMap<>();
    private Map<Long, Integer> showtimesPerMovie = new HashMap<>();
    private int totalShowtimesGenerated;
    private long existingShowtimesSkipped;
    private List<String> warnings = new ArrayList<>();

}
