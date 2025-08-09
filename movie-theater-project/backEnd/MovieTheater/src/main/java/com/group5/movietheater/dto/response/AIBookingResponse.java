package com.group5.movietheater.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class AIBookingResponse {
    private String bookingId;
    private String status; // "preview" | "confirmed" | "error"
    private String message;
    private BookingDetails bookingDetails;
    
    @Builder
    @Data
    public static class BookingDetails {
        private String movieTitle;
        private String cinemaRoom;
        private LocalDateTime showtime;
        private List<SeatInfo> seats;
        private BigDecimal totalPrice;
        private LocalDateTime confirmExpiryTime;
        private String paymentUrl; // VNPay URL khi ready
    }
    
    @Builder
    @Data
    public static class SeatInfo {
        private String seatNumber;
        private String seatType;
        private BigDecimal price;
    }
}
