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
public class TransactionHistoryResponse {
    private String bookingId;
    private String paymentMethod;
    private BigDecimal amountPaid;
    private LocalDateTime paymentDate;
    private String status;
}
