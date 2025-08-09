package com.group5.movietheater.dto.response;

import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.enums.SeatType;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SeatResponse {
    private String id;
    private SeatStatus status;
    private SeatType type;
}
