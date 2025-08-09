package com.group5.movietheater.service;

import org.springframework.security.core.Authentication;

import com.group5.movietheater.dto.request.LoyaltyPointsAdjustmentRequest;
import com.group5.movietheater.dto.request.UpdateTierRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface LoyaltyService {
    ResponseObject getLoyaltyInfoByUserId(Long userId);

    ResponseObject getLoyaltyInfoByAuthUser(Authentication authentication);

    ResponseObject getAllLoyaltyPrograms(int page, int size);

    ResponseObject getAvailableLoyaltyPrograms(int page, int size);

    ResponseObject getTiersByLoyaltyId(Long loyaltyId);

    ResponseObject updateTierDiscount(Long tierId, UpdateTierRequest request);

    ResponseObject getTierById(Long tierId);

    ResponseObject adjustLoyaltyPoints(
            Long userId, LoyaltyPointsAdjustmentRequest request, Authentication authentication);

    ResponseObject searchCustomerById(Long userId);

    ResponseObject searchCustomerByEmail(String email);

    ResponseObject searchCustomerByPhone(String phone);

    ResponseObject getPointHistoryForAuthUser(Authentication authentication, int page, int size);

    ResponseObject getPointHistoryForUser(Long userId, int page, int size);
}
