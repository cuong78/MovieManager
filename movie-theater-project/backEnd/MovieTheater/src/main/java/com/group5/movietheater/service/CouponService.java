package com.group5.movietheater.service;

import org.springframework.http.ResponseEntity;

import com.group5.movietheater.dto.request.CouponRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface CouponService {
    ResponseEntity<ResponseObject> createCoupon(CouponRequest request);

    ResponseEntity<ResponseObject> toggleCouponStatus(Long couponId);

    ResponseEntity<ResponseObject> updateCoupon(Long id, CouponRequest request);

    ResponseEntity<ResponseObject> deleteCoupon(Long id);

    ResponseEntity<ResponseObject> getAllCoupons(int page, int size);

    ResponseEntity<ResponseObject> getAvailableCoupons(int page, int size);

    ResponseEntity<ResponseObject> getUnavailableCoupons(int page, int size);

    ResponseEntity<ResponseObject> searchCoupons(String keyword, int page, int size);

    ResponseEntity<ResponseObject> getCouponByCode(String code);

    ResponseEntity<ResponseObject> getCouponById(Long id);
}
