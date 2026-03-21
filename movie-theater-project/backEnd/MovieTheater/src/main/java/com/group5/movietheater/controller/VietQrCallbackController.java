package com.group5.movietheater.controller;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.VietQrCallbackRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controller for VietQR callback endpoints.
 * These endpoints are called BY VietQR (not by frontend),
 * and are whitelisted from JWT authentication.
 */
@RestController
@Tag(name = "VietQR Callback", description = "Endpoints for VietQR payment callbacks")
@RequiredArgsConstructor
@Slf4j
public class VietQrCallbackController {

    private static final int TOKEN_EXPIRY_SECONDS = 300;

    private final PaymentService paymentService;

    @Value("${vietqr.callback.username}")
    private String callbackUsername;

    @Value("${vietqr.callback.password}")
    private String callbackPassword;

    @Value("${vietqr.callback.secret-key}")
    private String callbackSecretKey;

    /**
     * API Get Token — VietQR gọi endpoint này để lấy Bearer token.
     * VietQR dùng Basic Auth với username/password mà mình cung cấp.
     * Sau đó VietQR dùng token này để gọi API Transaction Sync.
     */
    @PostMapping("/api/token_generate")
    @Operation(summary = "VietQR Get Token (called by VietQR)")
    public ResponseEntity<?> generateToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // Validate Basic Auth
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "FAILED", "message", "Missing or invalid Authorization header"));
        }

        String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(authHeader.substring(6)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "FAILED", "message", "Invalid Base64 encoding"));
        }

        String[] parts = decoded.split(":", 2);
        if (parts.length != 2 || !callbackUsername.equals(parts[0]) || !callbackPassword.equals(parts[1])) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "FAILED", "message", "Invalid credentials"));
        }

        // Generate a Bearer token using HMAC-SHA256 of timestamp with our secret key
        try {
            String timestamp = String.valueOf(Instant.now().getEpochSecond());
            String token = generateHmacToken(timestamp);

            log.info("VietQR token generated successfully");
            return ResponseEntity.ok(Map.of(
                    "access_token", token,
                    "token_type", "Bearer",
                    "expires_in", TOKEN_EXPIRY_SECONDS));
        } catch (Exception e) {
            log.error("Error generating token for VietQR", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "FAILED", "message", "Token generation failed"));
        }
    }

    /**
     * API Transaction Sync — VietQR gọi endpoint này khi có biến động số dư.
     * VietQR dùng Bearer token đã lấy từ API Get Token trước đó.
     */
    @PostMapping("/bank/api/transaction-sync")
    @Operation(summary = "VietQR Transaction Sync (called by VietQR)")
    public ResponseEntity<?> transactionSync(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody VietQrCallbackRequest callbackRequest) {

        // Validate Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", true,
                            "errorReason", "UNAUTHORIZED",
                            "toastMessage", "Missing or invalid Authorization header",
                            "object", (Object) null));
        }

        String token = authHeader.substring(7);
        if (!validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", true,
                            "errorReason", "INVALID_TOKEN",
                            "toastMessage", "Invalid or expired token",
                            "object", (Object) null));
        }

        // Process the callback
        try {
            ResponseObject result = paymentService.handleVietQrCallback(callbackRequest);
            return ResponseEntity.ok(Map.of(
                    "error", false,
                    "errorReason", "",
                    "toastMessage", result.getMessage(),
                    "object", Map.of("reftransactionid",
                            callbackRequest.getTransactionid() != null ? callbackRequest.getTransactionid() : "")));
        } catch (Exception e) {
            log.error("Error processing VietQR callback", e);
            return ResponseEntity.ok(Map.of(
                    "error", true,
                    "errorReason", "PROCESSING_ERROR",
                    "toastMessage", "Error processing transaction: " + e.getMessage(),
                    "object", (Object) null));
        }
    }

    // ========== Private Methods ==========

    private String generateHmacToken(String data) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA256");
        hmac.init(new SecretKeySpec(callbackSecretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return data + "." + sb.toString();
    }

    private boolean validateToken(String token) {
        try {
            String[] parts = token.split("\\.", 2);
            if (parts.length != 2) return false;

            String timestamp = parts[0];
            long tokenTime = Long.parseLong(timestamp);
            long now = Instant.now().getEpochSecond();

            // Token must not be older than TOKEN_EXPIRY_SECONDS
            if (now - tokenTime > TOKEN_EXPIRY_SECONDS) return false;

            // Verify HMAC
            String expectedToken = generateHmacToken(timestamp);
            return token.equals(expectedToken);
        } catch (Exception e) {
            log.warn("Token validation failed", e);
            return false;
        }
    }
}
