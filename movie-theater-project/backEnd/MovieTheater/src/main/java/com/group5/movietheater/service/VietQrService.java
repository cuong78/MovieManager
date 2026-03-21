package com.group5.movietheater.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.group5.movietheater.config.VietQrConfig;
import com.group5.movietheater.dto.request.VietQrGenerateRequest;
import com.group5.movietheater.dto.response.VietQrTokenResponse;
import com.group5.movietheater.entity.Booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class VietQrService {

    private final VietQrConfig vietQrConfig;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${vietqr.api.username}")
    private String apiUsername;

    @Value("${vietqr.api.password}")
    private String apiPassword;

    @Value("${vietqr.api.base-url}")
    private String apiBaseUrl;

    // In-memory token cache
    private String cachedToken;
    private Instant tokenExpiry = Instant.EPOCH;

    /**
     * Get VietQR API token (cached, auto-refresh)
     */
    public synchronized String getVietQrToken() {
        if (cachedToken != null && Instant.now().isBefore(tokenExpiry)) {
            return cachedToken;
        }

        String url = apiBaseUrl + "/vqr/api/token_generate";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String credentials = apiUsername + ":" + apiPassword;
        String encodedCredentials = Base64.getEncoder().encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + encodedCredentials);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            ResponseEntity<VietQrTokenResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, request, VietQrTokenResponse.class);

            VietQrTokenResponse body = response.getBody();
            if (body != null && body.getAccessToken() != null) {
                cachedToken = body.getAccessToken();
                // Refresh 30 seconds before actual expiry
                int expiresIn = body.getExpiresIn() != null ? body.getExpiresIn() : 300;
                tokenExpiry = Instant.now().plusSeconds(expiresIn - 30);
                log.info("VietQR token obtained, expires in {}s", expiresIn);
                return cachedToken;
            }

            throw new RuntimeException("Failed to get VietQR token: " +
                    (body != null ? body.getMessage() : "null response"));
        } catch (Exception e) {
            log.error("Error getting VietQR token", e);
            throw new RuntimeException("Error getting VietQR token: " + e.getMessage(), e);
        }
    }

    /**
     * Generate VietQR QR code for a booking
     * Returns the QR code data (base64 image string)
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> generateQrCode(Booking booking) {
        String token = getVietQrToken();
        String url = apiBaseUrl + "/vqr/api/qr/generate-customer";

        // orderId max 13 chars — use last 13 chars of bookingId
        String bookingId = booking.getBookingId();
        String orderId = bookingId.length() > 13
                ? bookingId.substring(bookingId.length() - 13)
                : bookingId;

        // content max 23 chars, no special chars, no Vietnamese diacritics
        String content = "MV " + orderId;
        if (content.length() > 23) {
            content = content.substring(0, 23);
        }

        VietQrGenerateRequest body = VietQrGenerateRequest.builder()
                .bankCode(vietQrConfig.getBankCode())
                .bankAccount(vietQrConfig.getAccountNo())
                .userBankName(vietQrConfig.getAccountName())
                .amount(booking.getTotalPrice().longValue())
                .content(content)
                .orderId(orderId)
                .qrType(0) // Dynamic QR
                .transType("C") // Credit (receive money)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<VietQrGenerateRequest> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, request, Map.class);

            Map<String, Object> responseBody = response.getBody();
            if (responseBody == null) {
                throw new RuntimeException("Empty response from VietQR Generate QR API");
            }

            log.info("VietQR QR code generated for booking: {}, orderId: {}", bookingId, orderId);
            log.info("VietQR full response: {}", responseBody);

            // Extract the full content from VietQR's API response
            // VietQR returns "content" with their prefix already added, e.g. "VQRacabf5605e MV f44ca3ce60c8"
            String fullContent = content; // fallback to our original content
            if (responseBody.containsKey("content") && responseBody.get("content") != null) {
                String vietqrContent = String.valueOf(responseBody.get("content"));
                if (!vietqrContent.isEmpty()) {
                    fullContent = vietqrContent;
                    log.info("Using content from VietQR response: {}", fullContent);
                }
            }

            // Build a direct QR image URL using VietQR's free image API
            // Use the full content (with VietQR prefix) so the bank transfer matches
            String qrImageUrl = String.format(
                    "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%d&addInfo=%s&accountName=%s",
                    vietQrConfig.getBankCode(),
                    vietQrConfig.getAccountNo(),
                    booking.getTotalPrice().longValue(),
                    java.net.URLEncoder.encode(fullContent, StandardCharsets.UTF_8),
                    java.net.URLEncoder.encode(vietQrConfig.getAccountName(), StandardCharsets.UTF_8));

            responseBody.put("qrDataURL", qrImageUrl);
            return responseBody;
        } catch (Exception e) {
            log.error("Error generating VietQR code for booking: {}", bookingId, e);
            throw new RuntimeException("Error generating VietQR code: " + e.getMessage(), e);
        }
    }
}
