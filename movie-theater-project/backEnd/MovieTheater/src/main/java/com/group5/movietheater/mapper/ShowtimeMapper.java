package com.group5.movietheater.mapper;

import org.springframework.stereotype.Component;

@Component
public class ShowtimeMapper {

    private final ShowtimeDetailMapper showtimeDetailMapper;

    public ShowtimeMapper(ShowtimeDetailMapper showtimeDetailMapper) {
        this.showtimeDetailMapper = showtimeDetailMapper;
    }


}
