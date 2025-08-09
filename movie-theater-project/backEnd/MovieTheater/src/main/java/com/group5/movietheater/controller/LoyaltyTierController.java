package com.group5.movietheater.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.UpdateTierRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.LoyaltyService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/LoyaltyTier")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
public class LoyaltyTierController {
    private final LoyaltyService loyaltyService;

    @GetMapping("/{loyaltyId}")
    @PreAuthorize("hasAuthority('LOYALTYADMIN_MANAGE')")
    public ResponseObject getTiersByLoyaltyProgram(@PathVariable Long loyaltyId) {
        return loyaltyService.getTiersByLoyaltyId(loyaltyId);
    }

    @PutMapping("/{tierId}")
    @PreAuthorize("hasAuthority('LOYALTYADMIN_MANAGE')")
    public ResponseObject updateTierDiscount(@PathVariable Long tierId, @RequestBody UpdateTierRequest request) {
        return loyaltyService.updateTierDiscount(tierId, request);
    }

    @GetMapping("/tier/{tierId}")
    @PreAuthorize("hasAuthority('LOYALTYADMIN_MANAGE')")
    public ResponseObject getTierById(@PathVariable Long tierId) {
        return loyaltyService.getTierById(tierId);
    }
}
