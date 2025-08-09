package com.group5.movietheater.dto.request;
import lombok.Data;
import java.util.List;

@Data
public class AIBookingRequest {
    private Long showtimeDetailId;
    private List<Long> seatIds;
    private String message; // AI message for context
}
