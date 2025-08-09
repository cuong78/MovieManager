package com.group5.movietheater.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.group5.movietheater.entity.Transaction;

public interface TransactionRepositoryCustom {
    Page<Transaction> searchTransactionsCustom(
            String email,
            String bookingId,
            String status,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable);
}
