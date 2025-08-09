package com.group5.movietheater.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.TransactionHistoryRequest;
import com.group5.movietheater.dto.request.TransactionSearchRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.service.TransactionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transactions")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@Tag(name = "Transaction Management")
public class TransactionController {

    private final TransactionService transactionService;

    // ========== ADMIN APIs ==========

    @SecurityRequirement(name = "api")
    @GetMapping("/transactions/search")
    @Operation(summary = "Search transactions with query parameters")
    public ResponseEntity<ResponseObject> searchTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String bookingId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {

        TransactionSearchRequest request = new TransactionSearchRequest();
        request.setEmail(email);
        request.setBookingId(bookingId);
        request.setStatus(status);
        request.setFromDate(fromDate);
        request.setToDate(toDate);

        return ResponseEntity.ok(transactionService.searchTransactions(request, page, size));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Get all transactions (Admin only)")
    public ResponseEntity<ResponseObject> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/admin/by-movie/{movieId}")
    @Operation(summary = "Get transactions by movie (Admin only)")
    public ResponseEntity<ResponseObject> getTransactionsByMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(transactionService.getTransactionsByMovie(movieId));
    }

    @GetMapping("/admin/by-room-and-date")
    @Operation(summary = "Get transactions by room and date (Admin only)")
    public ResponseEntity<ResponseObject> getTransactionsByRoomAndDate(
            @RequestParam Long roomId, @RequestParam LocalDate date) {
        return ResponseEntity.ok(transactionService.getTransactionsByRoomAndDate(roomId, date));
    }

    // ========== MEMBER APIs ==========

    @GetMapping("/my-transactions")
    @PreAuthorize("hasAnyAuthority('MY_TRANSACTION')")
    @Operation(summary = "Get all transactions of current user")
    public ResponseEntity<ResponseObject> getMyTransactions() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();
        return ResponseEntity.ok(transactionService.getTransactionsByUser(email));
    }

    @GetMapping("/my-transactions/movie/{movieId}")
    @Operation(summary = "Get my transactions by movie")
    public ResponseEntity<ResponseObject> getMyTransactionsByMovie(@PathVariable Long movieId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();
        return ResponseEntity.ok(transactionService.getUserTransactionsByMovie(email, movieId));
    }




    @SecurityRequirement(name = "api")
    @PostMapping("/transactions/my-history")
    public ResponseEntity<ResponseObject> getMyTransactionHistory(
            @RequestBody TransactionHistoryRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();
        return ResponseEntity.ok(transactionService.getMyTransactionHistory(email, request, page, size));
    }
}
