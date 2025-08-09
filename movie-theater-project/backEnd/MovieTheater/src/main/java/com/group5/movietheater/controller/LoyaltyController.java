package com.group5.movietheater.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.LoyaltyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/loyalty")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
@EnableMethodSecurity
public class LoyaltyController {

    // Constant to avoid duplicate literals
    private static final String PERM_LOYALTY_MANAGE_ANY = "hasAnyAuthority('LOYALTY_MANAGE')";

    private final LoyaltyService loyaltyService;

    @GetMapping("/user/{userId}")
    @PreAuthorize(PERM_LOYALTY_MANAGE_ANY)
    public ResponseEntity<ResponseObject> getLoyaltyInfoByUserId(@PathVariable Long userId) {
        ResponseObject response = loyaltyService.getLoyaltyInfoByUserId(userId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/me")
    @PreAuthorize(PERM_LOYALTY_MANAGE_ANY)
    public ResponseEntity<ResponseObject> getLoyaltyInfoByAuthUser(Authentication authentication) {
        ResponseObject response = loyaltyService.getLoyaltyInfoByAuthUser(authentication);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @Operation(summary = "Get all loyalty programs (paginated)")
    @GetMapping("/programs")
    @PreAuthorize(PERM_LOYALTY_MANAGE_ANY)
    public ResponseEntity<?> getAllLoyaltyPrograms(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(loyaltyService.getAllLoyaltyPrograms(page, size));
    }

    @Operation(summary = "Get available loyalty programs (paginated)")
    @GetMapping("/programs/available")
    @PreAuthorize(PERM_LOYALTY_MANAGE_ANY)
    public ResponseEntity<?> getAvailableLoyaltyPrograms(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(loyaltyService.getAvailableLoyaltyPrograms(page, size));
    }

    @Operation(summary = "Get point history for authenticated user (paginated)")
    @GetMapping("/point-history")
    @PreAuthorize("hasAuthority('LOYALTY_MANAGE')")
    public ResponseEntity<ResponseObject> getPointHistoryForAuthUser(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ResponseObject response = loyaltyService.getPointHistoryForAuthUser(authentication, page, size);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
