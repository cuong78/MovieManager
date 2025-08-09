package com.group5.movietheater.service;

import java.time.LocalDate;

import com.group5.movietheater.dto.request.ShowtimeDetailRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface ShowtimeDetailService {
    ResponseObject createShowtimeDetail(ShowtimeDetailRequest request, Long ShowtimeID);

    ResponseObject getShowtimeDetailById(Long id);

    ResponseObject deleteShowtimeDetail(Long id);

    ResponseObject getSeatsForShowtimeDetail(Long id);

    ResponseObject getUpcomingShowDates(Long movieId);

    ResponseObject getShowtimeByMovieId(Long movieId);

    ResponseObject getAllShowtimeDetails();

    ResponseObject getShowtimeDetailsByMovieId(Long movieId);

    ResponseObject getShowtimeDetailsByCinemaRoomId(Long cinemaRoomId);

    ResponseObject getShowtimeDetailsByDate(LocalDate date);

    ResponseObject getShowtimeDetailsByRoomAndDate(Long cinemaRoomId, LocalDate date);
}
