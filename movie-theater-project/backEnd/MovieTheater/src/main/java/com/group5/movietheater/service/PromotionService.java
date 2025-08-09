package com.group5.movietheater.service;

import org.springframework.http.ResponseEntity;

import com.group5.movietheater.dto.request.PromotionRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface PromotionService {
    ResponseEntity<ResponseObject> getAllPromotions(int page, int size);

    ResponseEntity<ResponseObject> createPromotion(PromotionRequest request);

    ResponseEntity<ResponseObject> searchPromotions(String keyword, int page, int size);

    ResponseEntity<ResponseObject> updatePromotion(Long id, PromotionRequest request);

    ResponseEntity<ResponseObject> deletePromotion(Long id);

    ResponseEntity<ResponseObject> getUpcomingOrAvailablePromotions();

    ResponseEntity<ResponseObject> getAvailablePromotions();

    ResponseEntity<ResponseObject> getUnavailablePromotions();

    ResponseEntity<ResponseObject> getAvailablePromotionById(Long id);

    ResponseEntity<ResponseObject> getPromotionById(Long id);

    ResponseObject getPromotionPageCount(int size);

    ResponseEntity<ResponseObject> togglePromotionStatus(Long id);

    ResponseEntity<ResponseObject> assignLoyaltyTier(Long promotionId, Long loyaltyTierId);
}
