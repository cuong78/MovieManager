package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.CouponRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.CouponService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@SecurityRequirement(name = "api")
public class CouponController {

    private final CouponService couponService;
    private static final String PERM_COUPON_MANAGE = "hasAnyAuthority('COUPON_MANAGE')";
    private static final String ID_PATH = "/{id}";


    @PreAuthorize(PERM_COUPON_MANAGE)
    @PostMapping
    public ResponseEntity<ResponseObject> createCoupon(@Valid @RequestBody CouponRequest request) {
        return couponService.createCoupon(request);
    }

    @PreAuthorize(PERM_COUPON_MANAGE)
    @GetMapping
    public ResponseEntity<ResponseObject> getAllCoupons(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return couponService.getAllCoupons(page, size);
    }

    @PreAuthorize(PERM_COUPON_MANAGE)
    @GetMapping("/getAvailable")
    public ResponseEntity<ResponseObject> getAvailableCoupons(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return couponService.getAvailableCoupons(page, size);
    }

    @PreAuthorize(PERM_COUPON_MANAGE)
    @GetMapping("/getUnavailable")
    public ResponseEntity<ResponseObject> getUnavailableCoupons(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return couponService.getUnavailableCoupons(page, size);
    }

    @GetMapping("/search")
    @PreAuthorize(PERM_COUPON_MANAGE)
    public ResponseEntity<ResponseObject> searchCoupons(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return couponService.searchCoupons(keyword, page, size);
    }

    @PreAuthorize(PERM_COUPON_MANAGE)
    @GetMapping(ID_PATH)
    public ResponseEntity<ResponseObject> getCouponById(@PathVariable Long id) {
        return couponService.getCouponById(id);
    }

    @PreAuthorize(PERM_COUPON_MANAGE)
    @PatchMapping(ID_PATH)
    public ResponseEntity<ResponseObject> toggleStatus(@PathVariable Long id) {
        return couponService.toggleCouponStatus(id);
    }

    @PutMapping(ID_PATH)
    @PreAuthorize(PERM_COUPON_MANAGE)
    public ResponseEntity<ResponseObject> updateCoupon(
            @PathVariable Long id, @Valid @RequestBody CouponRequest request) {
        return couponService.updateCoupon(id, request);
    }

    @DeleteMapping(ID_PATH)
    @PreAuthorize(PERM_COUPON_MANAGE)
    public ResponseEntity<ResponseObject> deleteCoupon(@PathVariable Long id) {
        return couponService.deleteCoupon(id);
    }

    @GetMapping("/check")
    public ResponseEntity<ResponseObject> getCouponByCode(@RequestParam String code) {
        return couponService.getCouponByCode(code);
    }
}
