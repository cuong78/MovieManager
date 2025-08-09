package com.group5.movietheater.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.TransactionHistoryResponse;
import com.group5.movietheater.dto.response.TransactionResponse;
import com.group5.movietheater.dto.response.TransactionSearchResponse;
import com.group5.movietheater.entity.Transaction;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }

        return TransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .bookingId(
                        transaction.getBooking() != null
                                ? transaction.getBooking().getBookingId()
                                : null)
                .userId(String.valueOf(transaction.getUserId()))
                .movieId(transaction.getMovieId())
                .movieTitle(transaction.getMovieName())
                .transactionDate(transaction.getTransactionDate())
                .status(transaction.getStatus())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .build();
    }

    public TransactionSearchResponse toTransactionSearchResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }

        return TransactionSearchResponse.builder()
                .transactionId(transaction.getTransactionId())
                .bookingId(
                        transaction.getBooking() != null
                                ? transaction.getBooking().getBookingId()
                                : null)
                .customerName(
                        transaction.getBooking() != null
                                        && transaction.getBooking().getUser() != null
                                ? transaction.getBooking().getUser().getFullName()
                                : "Unknown")
                .paymentMethod(transaction.getType())
                .amountPaid(transaction.getAmount())
                .paymentDate(transaction.getTransactionDate())
                .status(transaction.getStatus())
                .errorMessage(getErrorMessage(transaction.getStatus()))
                .build();
    }

    public List<TransactionSearchResponse> toTransactionSearchResponseList(List<Transaction> transactions) {
        return transactions.stream().map(this::toTransactionSearchResponse).toList();
    }

    private String getErrorMessage(String status) {
        return switch (status.toUpperCase()) {
            case "FAILED" -> "Transaction details unavailable. Please try again later.";
            case "PENDING" -> "No payment records found for the selected criteria.";
            default -> null; // SUCCESS không cần lỗi
        };
    }

    public TransactionHistoryResponse toTransactionHistoryResponse(Transaction transaction) {
        if (transaction == null) return null;

        return TransactionHistoryResponse.builder()
                .bookingId(
                        transaction.getBooking() != null
                                ? transaction.getBooking().getBookingId()
                                : null)
                .paymentMethod(transaction.getType())
                .amountPaid(transaction.getAmount())
                .paymentDate(transaction.getTransactionDate())
                .status(transaction.getStatus())
                .build();
    }

    public List<TransactionHistoryResponse> toTransactionHistoryList(List<Transaction> transactions) {
        return transactions.stream().map(this::toTransactionHistoryResponse).toList();
    }
}
