package com.group5.movietheater.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.LoyaltyPointsAdjustmentRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.LoyaltyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/loyalty/admin")
@SecurityRequirement(name = "api")
public class LoyaltyAdminController {

    // Constant to avoid duplicate literals
    private static final String PERM_LOYALTYADMIN_MANAGE = "hasAuthority('LOYALTYADMIN_MANAGE')";

    private final LoyaltyService loyaltyService;

    public LoyaltyAdminController(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    @Operation(summary = "Search customer by ID")
    @GetMapping("/id/{userId}")
    @PreAuthorize(PERM_LOYALTYADMIN_MANAGE)
    public ResponseEntity<?> searchById(@PathVariable Long userId) {
        return ResponseEntity.ok(loyaltyService.searchCustomerById(userId));
    }

    @Operation(summary = "Search customer by email")
    @GetMapping("/email")
    @PreAuthorize(PERM_LOYALTYADMIN_MANAGE)
    public ResponseEntity<?> searchByEmail(@RequestParam String email) {
        return ResponseEntity.ok(loyaltyService.searchCustomerByEmail(email));
    }

    @Operation(summary = "Search customer by phone")
    @GetMapping("/phone")
    @PreAuthorize(PERM_LOYALTYADMIN_MANAGE)
    public ResponseEntity<?> searchByPhone(@RequestParam String phone) {
        return ResponseEntity.ok(loyaltyService.searchCustomerByPhone(phone));
    }

    @Operation(summary = "Adjust customer loyalty points")
    @PostMapping("/{userId}/adjust-points")
    @PreAuthorize(PERM_LOYALTYADMIN_MANAGE)
    public ResponseEntity<?> adjustLoyaltyPoints(
            @PathVariable Long userId,
            @RequestBody LoyaltyPointsAdjustmentRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(loyaltyService.adjustLoyaltyPoints(userId, request, authentication));
    }

    @Operation(summary = "Get point history for specific user (paginated)")
    @GetMapping("/{userId}/point-history")
    @PreAuthorize(PERM_LOYALTYADMIN_MANAGE)
    public ResponseEntity<ResponseObject> getPointHistoryForUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ResponseObject response = loyaltyService.getPointHistoryForUser(userId, page, size);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
