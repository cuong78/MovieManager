package com.group5.movietheater.service;

import java.time.LocalDate;

import com.group5.movietheater.dto.request.TransactionHistoryRequest;
import com.group5.movietheater.dto.request.TransactionSearchRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface TransactionService {
    ResponseObject getAllTransactions();

    ResponseObject getTransactionsByMovie(Long movieId);

    ResponseObject getTransactionsByRoomAndDate(Long roomId, LocalDate date);

    ResponseObject getTransactionsByUser(String email);

    ResponseObject getUserTransactionsByMovie(String email, Long movieId);

    ResponseObject searchTransactions(TransactionSearchRequest request, int page, int size);

    ResponseObject getMyTransactionHistory(String email, TransactionHistoryRequest request, int page, int size);
}
