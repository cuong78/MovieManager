package com.group5.movietheater.event;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShowtimeModifiedEvent {
    private final Long movieId;
    private final Long showtimeDetailId;
    private final String action; // CREATE, UPDATE, DELETE
    private final LocalDateTime timestamp;

    public ShowtimeModifiedEvent(Long movieId, Long showtimeDetailId, String action) {
        this.movieId = movieId;
        this.showtimeDetailId = showtimeDetailId;
        this.action = action;
        this.timestamp = LocalDateTime.now();
    }
}
