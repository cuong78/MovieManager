package com.group5.movietheater.dto.request;

import java.util.List;

import lombok.Data;

@Data
public class BookingRequest {
    private Long showtimeDetailId;
    private List<Long> seatIds;
}
