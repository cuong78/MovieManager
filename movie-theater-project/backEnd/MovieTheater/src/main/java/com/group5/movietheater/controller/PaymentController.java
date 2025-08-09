package com.group5.movietheater.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payment")
@SecurityRequirement(name = "api")
@Tag(name = "Payment Management", description = "APIs for payment processing")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-vnpay-url")
    @Operation(summary = "Create VNPay payment URL")
    public ResponseEntity<ResponseObject> createVnPayUrl() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();

        return ResponseEntity.ok(paymentService.createVnPayUrl(email));
    }

    @GetMapping("/vnpay-return")
    @Operation(summary = "VNPay return URL handler")
    public ResponseEntity<Map<String, String>> handleVNPayReturn(@RequestParam Map<String, String> params) {
        Map<String, String> response = paymentService.handleVNPayReturn(params);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/vnpay-ipn")
    @Operation(summary = "VNPay IPN handler")
    public ResponseEntity<Map<String, String>> handleVNPayIPN(@RequestParam Map<String, String> params) {
        Map<String, String> response = paymentService.handleVNPayIPN(params);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cash")
    @Operation(summary = "Process cash payment")
    public ResponseEntity<ResponseObject> processCashPayment(@RequestParam BigDecimal cashAmount) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();

        return ResponseEntity.ok(paymentService.processCashPayment(email, cashAmount));
    }
}
