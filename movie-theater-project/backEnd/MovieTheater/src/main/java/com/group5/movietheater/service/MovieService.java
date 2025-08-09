package com.group5.movietheater.service;

import java.util.Set;

import com.group5.movietheater.dto.request.MovieRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface MovieService {
    ResponseObject createMovie(MovieRequest req);

    ResponseObject updateMovie(Long id, MovieRequest request);

    ResponseObject deleteMovie(Long id);

    ResponseObject getAllMovies(int page, int size);

    ResponseObject getMovieDetailById(Long id);

    ResponseObject getUpcomingMovies(int page, int size);

    ResponseObject getMoviesWithBookingCount(int page, int size);

    ResponseObject getMoviePageCount(int size);

    ResponseObject getMoviesWithoutShowtimes(int page, int size);

    ResponseObject searchMovies(String keyword, String type, int page, int size, Set<String> roleNames);

    ResponseObject searchAllMoviesForAdmin(String keyword, int page, int size);
}
