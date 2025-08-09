package com.group5.movietheater.dto.request;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionSearchRequest {
    private String email;
    private String bookingId;
    private String status; // "SUCCESS", "FAILED", "PENDING"
    private LocalDateTime fromDate;
    private LocalDateTime toDate;
}
