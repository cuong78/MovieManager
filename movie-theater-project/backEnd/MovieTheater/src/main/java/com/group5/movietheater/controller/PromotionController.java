package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.PromotionRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.PromotionService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/promotions")
@EnableMethodSecurity
@RequiredArgsConstructor
public class PromotionController {

    private static final String PERM_PROMOTION_MANAGE = "hasAnyAuthority('PROMOTION_MANAGE')";
    private static final String API_SECURITY_REQUIREMENT = "api";
    private static final int MAX_KEYWORD_LENGTH = 28;

    private final PromotionService promotionService;

    @GetMapping("/getAll")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> getAllPromotions(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return promotionService.getAllPromotions(page, size);
    }

    @GetMapping("/search")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> searchPromotions(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (keyword.length() > MAX_KEYWORD_LENGTH) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject(400, "Keyword must not exceed 28 characters", null));
        }
        return promotionService.searchPromotions(keyword, page, size);
    }

    @PostMapping
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> createPromotion(@Valid @RequestBody PromotionRequest request) {
        return promotionService.createPromotion(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> updatePromotion(
            @PathVariable Long id, @Valid @RequestBody PromotionRequest request) {
        return promotionService.updatePromotion(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> deletePromotion(@PathVariable Long id) {
        return promotionService.deletePromotion(id);
    }

    @GetMapping("/UpcomingOrAvailable")
    public ResponseEntity<ResponseObject> getUpcomingOrAvailablePromotions() {
        return promotionService.getUpcomingOrAvailablePromotions();
    }

    @GetMapping("/Available")
    public ResponseEntity<ResponseObject> getAvailablePromotions() {
        return promotionService.getAvailablePromotions();
    }

    @GetMapping("/Unavailable")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> getUnavailablePromotions() {
        return promotionService.getUnavailablePromotions();
    }

    @GetMapping("/{id}")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> getPromotionById(@PathVariable Long id) {
        return promotionService.getPromotionById(id);
    }

    @GetMapping("/getAvailableById/{id}")
    public ResponseEntity<ResponseObject> getAvailablePromotionById(@PathVariable Long id) {
        return promotionService.getAvailablePromotionById(id);
    }

    @GetMapping("/page-count")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> getPromotionPageCount(@RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(promotionService.getPromotionPageCount(size));
    }

    @PatchMapping("/toggleStatus/{id}")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> togglePromotionStatus(@PathVariable Long id) {
        return promotionService.togglePromotionStatus(id);
    }

    @PutMapping("/assign-loyalty/{promotionId}")
    @PreAuthorize(PERM_PROMOTION_MANAGE)
    @SecurityRequirement(name = API_SECURITY_REQUIREMENT)
    public ResponseEntity<ResponseObject> assignLoyaltyTierToPromotion(
            @PathVariable Long promotionId, @RequestParam(required = false) Long loyaltyTierId) {
        return promotionService.assignLoyaltyTier(promotionId, loyaltyTierId);
    }


}
