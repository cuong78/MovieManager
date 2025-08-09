package com.group5.movietheater.service;

import com.group5.movietheater.dto.request.ShowtimeRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface ShowtimeService {
    ResponseObject createShowtime(ShowtimeRequest request);

    ResponseObject getShowtimeById(Long id);

    ResponseObject getAllShowtimes();

    ResponseObject getShowtimesByMovieId(Long movieId);

    ResponseObject getShowtimesByCinemaRoomId(Long cinemaRoomId);

    ResponseObject deleteShowtime(Long id);
}
