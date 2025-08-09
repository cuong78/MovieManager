package com.group5.movietheater.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ShowtimeResponse {
    private Long showtimeId;

    private Long movieId;
    private String movieTitle;
    private Long cinemaRoomId;
    private String cinemaRoomName;
    private boolean deleted;
}
