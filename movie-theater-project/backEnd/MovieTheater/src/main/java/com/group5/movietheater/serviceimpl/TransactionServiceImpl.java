package com.group5.movietheater.serviceimpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.group5.movietheater.repository.CinemaRoomRepository;
import com.group5.movietheater.repository.MovieRepository;
import com.group5.movietheater.repository.TransactionRepository;
import com.group5.movietheater.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.TransactionHistoryRequest;
import com.group5.movietheater.dto.request.TransactionSearchRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.TransactionHistoryResponse;
import com.group5.movietheater.dto.response.TransactionResponse;
import com.group5.movietheater.dto.response.TransactionSearchResponse;
import com.group5.movietheater.entity.Transaction;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.TransactionMapper;

import com.group5.movietheater.service.TransactionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    // Fix 1: Extract duplicate string literal as a constant
    private static final String USER_NOT_FOUND_MESSAGE = "User not found with email: ";

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final CinemaRoomRepository cinemaRoomRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public ResponseObject getAllTransactions() {
        List<Transaction> transactions = transactionRepository.findAllByOrderByTransactionDateDesc();
        List<TransactionResponse> responses =
                transactions.stream().map(transactionMapper::toResponse).collect(Collectors.toList());

        return new ResponseObject(HttpStatus.OK.value(), "All transactions retrieved successfully", responses);
    }

    @Override
    public ResponseObject getTransactionsByMovie(Long movieId) {
        // Validate movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie not found with id: " + movieId);
        }

        List<Transaction> transactions = transactionRepository.findByMovieIdOrderByTransactionDateDesc(movieId);
        List<TransactionResponse> responses =
                transactions.stream().map(transactionMapper::toResponse).collect(Collectors.toList());

        return new ResponseObject(HttpStatus.OK.value(), "Transactions for movie retrieved successfully", responses);
    }

    @Override
    public ResponseObject getTransactionsByRoomAndDate(Long roomId, LocalDate date) {
        // Validate room exists
        if (!cinemaRoomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Cinema room not found with id: " + roomId);
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        List<Transaction> transactions = transactionRepository
                .findByBookingTicketsShowtimeDetailShowtimeCinemaRoomCinemaRoomIdAndTransactionDateBetweenOrderByTransactionDateDesc(
                        roomId, startOfDay, endOfDay);

        List<TransactionResponse> responses =
                transactions.stream().map(transactionMapper::toResponse).collect(Collectors.toList());

        return new ResponseObject(
                HttpStatus.OK.value(), "Transactions for room and date retrieved successfully", responses);
    }

    @Override
    public ResponseObject getTransactionsByUser(String email) {
        // Validate user exists
        if (!userRepository.existsByEmail(email)) {
            throw new ResourceNotFoundException(USER_NOT_FOUND_MESSAGE + email);
        }
        Long userId = userRepository.findUserIdByEmail(email);
        if (userId == null) {
            throw new ResourceNotFoundException(USER_NOT_FOUND_MESSAGE + email);
        }

        List<Transaction> transactions = transactionRepository.findByUserIdOrderByTransactionDateDesc(userId);
        List<TransactionResponse> responses =
                transactions.stream().map(transactionMapper::toResponse).collect(Collectors.toList());

        return new ResponseObject(HttpStatus.OK.value(), "User transactions retrieved successfully", responses);
    }

    @Override
    public ResponseObject getUserTransactionsByMovie(String email, Long movieId) {
        // Validate user exists
        if (!userRepository.existsByEmail(email)) {
            throw new ResourceNotFoundException(USER_NOT_FOUND_MESSAGE + email);
        }

        // Validate movie exists
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie not found with id: " + movieId);
        }

        Long userId = userRepository.findUserIdByEmail(email);
        if (userId == null) {
            throw new ResourceNotFoundException(USER_NOT_FOUND_MESSAGE + email);
        }

        List<Transaction> transactions =
                transactionRepository.findByUserIdAndMovieIdOrderByTransactionDateDesc(userId, movieId);

        List<TransactionResponse> responses =
                transactions.stream().map(transactionMapper::toResponse).collect(Collectors.toList());

        return new ResponseObject(
                HttpStatus.OK.value(), "User transactions for movie retrieved successfully", responses);
    }

    @Override
    public ResponseObject searchTransactions(TransactionSearchRequest request, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        String email = clean(request.getEmail());
        String bookingId = clean(request.getBookingId());
        String status = clean(request.getStatus());
        LocalDateTime fromDate = request.getFromDate();
        LocalDateTime toDate = request.getToDate();

        Page<Transaction> pageResult = transactionRepository.searchTransactionsCustom(
                email, bookingId, status, fromDate, toDate, pageable);

        if (pageResult.isEmpty()) {
            return new ResponseObject(404, "No payment records found for the selected criteria", null);
        }

        List<TransactionSearchResponse> responses =
                transactionMapper.toTransactionSearchResponseList(pageResult.getContent());

        Map<String, Object> result = Map.of(
                "transactions", responses,
                "currentPage", pageResult.getNumber(),
                "totalPages", pageResult.getTotalPages(),
                "totalItems", pageResult.getTotalElements());

        return new ResponseObject(200, "Payment log loaded successfully", result);
    }

    @SuppressWarnings({"PMD.LiteralsFirstInComparisons", "PMD.InefficientEmptyStringCheck"})
    private String clean(String input) {

        if (input == null || input.trim().isEmpty() || input.trim().equalsIgnoreCase("string")) {
            return null;
        }
        return input.trim();
    }


    @Override
    public ResponseObject getMyTransactionHistory(String email, TransactionHistoryRequest request, int page, int size) {
        // Không thêm Sort vì đã có ORDER BY trong native query
        Pageable pageable = PageRequest.of(page, size);

        String status = clean(request.getStatus());

        Page<Transaction> pageResult = transactionRepository.findCustomerTransactions(
                email, status, request.getFromDate(), request.getToDate(), pageable);

        if (pageResult.isEmpty()) {
            return new ResponseObject(404, "You haven't made any payments yet.", null);
        }

        List<TransactionHistoryResponse> responses =
                transactionMapper.toTransactionHistoryList(pageResult.getContent());

        Map<String, Object> result = Map.of(
                "transactions", responses,
                "currentPage", pageResult.getNumber(),
                "totalPages", pageResult.getTotalPages(),
                "totalItems", pageResult.getTotalElements());

        return new ResponseObject(200, "Payment log loaded successfully", result);
    }
}