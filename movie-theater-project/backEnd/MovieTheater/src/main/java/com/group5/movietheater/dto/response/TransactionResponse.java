package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long transactionId;
    private String bookingId;
    private String movieTitle;
    private LocalDateTime transactionDate;
    private String userId;
    private Long movieId;
    private String status;
    private String type;
    private BigDecimal amount;
}
