package com.group5.movietheater.controller;

import java.math.BigDecimal;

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

    @PostMapping("/create-vietqr")
    @Operation(summary = "Create VietQR payment QR code")
    public ResponseEntity<ResponseObject> createVietQrPayment() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();

        return ResponseEntity.ok(paymentService.createVietQrPayment(email));
    }

    @GetMapping("/status")
    @Operation(summary = "Check payment status (for polling)")
    public ResponseEntity<ResponseObject> getPaymentStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();

        return ResponseEntity.ok(paymentService.getPaymentStatus(email));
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
