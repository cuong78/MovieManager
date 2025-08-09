package com.group5.movietheater.service;

import com.group5.movietheater.dto.request.ShowtimeGeneratorRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface ShowtimeGeneratorService {
    ResponseObject generateShowtimes(ShowtimeGeneratorRequest request);
}
