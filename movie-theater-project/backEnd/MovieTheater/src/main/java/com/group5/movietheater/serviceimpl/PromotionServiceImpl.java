package com.group5.movietheater.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.PromotionRequest;
import com.group5.movietheater.dto.response.PromotionResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.LoyaltyTier;
import com.group5.movietheater.entity.Promotion;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.repository.LoyaltyTierRepository;
import com.group5.movietheater.repository.PromotionRepository;
import com.group5.movietheater.service.PromotionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {

    // Constants to avoid duplicate string literals
    private static final String PROMOTIONS_KEY = "Promotions";
    private static final String PROMOTION_COUNT_KEY = "PromotionCount";
    private static final String PROMOTION_NOT_FOUND_MESSAGE = "Promotion not found";
    private static final String LOYALTY_TIER_NOT_FOUND_MESSAGE = "Loyalty tier not found";
    private static final String SUCCESS_STATUS_MESSAGE = "available";
    private static final String INACTIVE_STATUS_MESSAGE = "unavailable";

    // HTTP status codes and messages
    private static final int HTTP_OK = 200;
    private static final int HTTP_BAD_REQUEST = 400;

    private final PromotionRepository promotionRepository;
    private final LoyaltyTierRepository loyaltyTierRepository;

    // Fix: Add @Override annotation
    @Override
    public ResponseEntity<ResponseObject> getAllPromotions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Promotion> promotionPage = promotionRepository.findAll(pageable);

        List<PromotionResponse> responses = promotionPage.getContent().stream()
                .map(this::buildPromotionResponse)
                .toList();

        Map<String, Object> responseData =
                Map.of(PROMOTIONS_KEY, responses, PROMOTION_COUNT_KEY, promotionPage.getTotalElements());

        return ResponseEntity.ok(new ResponseObject(HTTP_OK, "Retrieved all promotions successfully", responseData));
    }

    private void checkValidDateTime(PromotionRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Start time must be before end time");
        }
    }

    @Override
    public ResponseEntity<ResponseObject> createPromotion(@Valid PromotionRequest request) {
        checkValidDateTime(request);
        try {
            LoyaltyTier requiredTier = null;
            if (request.getRequiredLoyaltyTierId() != null) {
                requiredTier = loyaltyTierRepository
                        .findById(request.getRequiredLoyaltyTierId())
                        .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_TIER_NOT_FOUND_MESSAGE));
            }

            Promotion promo = Promotion.builder()
                    .title(request.getTitle())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .discountType(request.getDiscountType())
                    .discountValue(request.getDiscountValue())
                    .description(request.getDescription())
                    .imageUrl(request.getImageUrl())
                    .status(true)
                    .requiredLoyaltyTier(requiredTier)
                    .build();

            Promotion savedPromo = promotionRepository.save(promo);
            PromotionResponse response = buildPromotionResponse(savedPromo);

            return ResponseEntity.ok(new ResponseObject(HTTP_OK, "Promotion created successfully.", response));
        } catch (Exception e) {
            // Preserve stack trace by using cause
            throw new BadRequestException("Unsuccessfully add.", e);
        }
    }

    @Override
    public ResponseEntity<ResponseObject> searchPromotions(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Promotion> promotionPage =
                promotionRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        keyword, keyword, pageable);

        List<PromotionResponse> filtered = promotionPage.getContent().stream()
                .map(this::buildPromotionResponse)
                .toList();

        Map<String, Object> responseData =
                Map.of(PROMOTIONS_KEY, filtered, PROMOTION_COUNT_KEY, promotionPage.getTotalElements());

        return ResponseEntity.ok(new ResponseObject(HTTP_OK, "Search results:", responseData));
    }

    @Override
    public ResponseEntity<ResponseObject> updatePromotion(Long id, @Valid PromotionRequest request) {
        Promotion promo = promotionRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PROMOTION_NOT_FOUND_MESSAGE));

        checkValidDateTime(request);
        try {
            LoyaltyTier requiredTier = null;
            if (request.getRequiredLoyaltyTierId() != null) {
                requiredTier = loyaltyTierRepository
                        .findById(request.getRequiredLoyaltyTierId())
                        .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_TIER_NOT_FOUND_MESSAGE));
            }

            promo.setTitle(request.getTitle());
            promo.setStartDate(request.getStartDate());
            promo.setEndDate(request.getEndDate());
            promo.setDiscountValue(request.getDiscountValue());
            promo.setDescription(request.getDescription());
            promo.setImageUrl(request.getImageUrl());
            promo.setRequiredLoyaltyTier(requiredTier);

            Promotion updatedPromo = promotionRepository.save(promo);
            PromotionResponse response = buildPromotionResponse(updatedPromo);

            return ResponseEntity.ok(new ResponseObject(HTTP_OK, "Promotion updated successfully", response));
        } catch (Exception e) {
            // Preserve stack trace by using cause
            throw new BadRequestException("Unsuccessfully updated.", e);
        }
    }

    @Override
    public ResponseEntity<ResponseObject> deletePromotion(Long id) {
        Promotion promo = promotionRepository.findById(id).orElse(null);
        if (promo == null) {
            throw new ResourceNotFoundException(PROMOTION_NOT_FOUND_MESSAGE);
        }

        if (promo.isStatus()) {
            throw new BadRequestException("Cannot delete active promotion");
        }

        promotionRepository.delete(promo);

        return ResponseEntity.ok(ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Promotion deleted successfully")
                .data(null)
                .build());
    }

    @Override
    public ResponseEntity<ResponseObject> getUpcomingOrAvailablePromotions() {
        LocalDateTime now = LocalDateTime.now();

        List<PromotionResponse> responses =
                promotionRepository.findByStartDateLessThanEqualAndEndDateGreaterThan(now.plusDays(7), now).stream()
                        .filter(Promotion::isStatus)
                        .map(this::buildPromotionResponse)
                        .toList();

        Map<String, Object> responseData = Map.of(PROMOTIONS_KEY, responses, PROMOTION_COUNT_KEY, responses.size());

        return ResponseEntity.ok(new ResponseObject(HTTP_OK, "Available promotions retrieved successfully", responseData));
    }

    @Override
    public ResponseEntity<ResponseObject> getAvailablePromotions() {
        LocalDateTime now = LocalDateTime.now();

        List<PromotionResponse> responses =
                promotionRepository.findByStartDateLessThanEqualAndEndDateGreaterThan(now, now).stream()
                        .filter(Promotion::isStatus)
                        .map(this::buildPromotionResponse)
                        .toList();

        Map<String, Object> responseData = Map.of(PROMOTIONS_KEY, responses, PROMOTION_COUNT_KEY, responses.size());
        return ResponseEntity.ok(new ResponseObject(HTTP_OK, "Available promotions retrieved successfully", responseData));
    }

    @Override
    public ResponseEntity<ResponseObject> getUnavailablePromotions() {
        LocalDateTime now = LocalDateTime.now();

        List<Promotion> allPromotions = promotionRepository.findAll();

        List<PromotionResponse> responses = allPromotions.stream()
                .filter(p -> !p.isStatus()
                        || p.getEndDate().isBefore(now)
                        || p.getStartDate().isAfter(now))
                .map(this::buildPromotionResponse)
                .toList();

        Map<String, Object> responseData = Map.of(PROMOTIONS_KEY, responses, PROMOTION_COUNT_KEY, responses.size());
        return ResponseEntity.ok(
                new ResponseObject(HTTP_OK, "Unavailable promotions retrieved successfully", responseData));
    }

    @Override
    public ResponseEntity<ResponseObject> getAvailablePromotionById(Long id) {
        Promotion promotion = promotionRepository.findById(id).orElse(null);
        if (promotion == null) {
            throw new BadRequestException(PROMOTION_NOT_FOUND_MESSAGE);
        }
        if (!promotion.isStatus()) {
            return ResponseEntity.badRequest().body(new ResponseObject(HTTP_BAD_REQUEST, "Promotion not available", null));
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startWindow = promotion.getStartDate().minusDays(7);
        LocalDateTime endWindow = promotion.getEndDate().plusMonths(3);

        if (now.isBefore(startWindow) || now.isAfter(endWindow)) {
            throw new BadRequestException("Promotion not available");
        }
        return getResponseObjectResponseEntity(promotion);
    }

    private ResponseEntity<ResponseObject> getResponseObjectResponseEntity(Promotion promotion) {
        PromotionResponse response = buildPromotionResponse(promotion);
        return ResponseEntity.ok(new ResponseObject(HTTP_OK, "Promotion retrieved successfully", response));
    }

    @Override
    public ResponseEntity<ResponseObject> getPromotionById(Long id) {
        Promotion promotion = promotionRepository.findById(id).orElse(null);
        if (promotion == null) {
            throw new BadRequestException(PROMOTION_NOT_FOUND_MESSAGE);
        }
        return getResponseObjectResponseEntity(promotion);
    }

    @Override
    public ResponseObject getPromotionPageCount(int size) {
        if (size <= 0) {
            throw new BadRequestException("Size must be greater than 0");
        }

        long totalPromotions = promotionRepository.count();
        int totalPages = (int) Math.ceil((double) totalPromotions / size);

        return new ResponseObject(HttpStatus.OK.value(), "Total pages for promotions", totalPages);
    }

    @Override
    public ResponseEntity<ResponseObject> togglePromotionStatus(Long id) {
        Promotion promotion = promotionRepository.findById(id).orElse(null);
        if (promotion == null) {
            throw new BadRequestException(PROMOTION_NOT_FOUND_MESSAGE);
        }

        promotion.setStatus(!promotion.isStatus());
        promotionRepository.save(promotion);

        String statusMessage = promotion.isStatus() ? SUCCESS_STATUS_MESSAGE : INACTIVE_STATUS_MESSAGE;
        return ResponseEntity.ok(new ResponseObject(
                HTTP_OK, "Promotion status updated to " + statusMessage, null));
    }

    @Override
    @Transactional
    public ResponseEntity<ResponseObject> assignLoyaltyTier(Long promotionId, Long loyaltyTierId) {
        Promotion promo = promotionRepository
                .findById(promotionId)
                .orElseThrow(() -> new ResourceNotFoundException(PROMOTION_NOT_FOUND_MESSAGE));

        LoyaltyTier tier = null;
        if (loyaltyTierId != null) {
            tier = loyaltyTierRepository
                    .findById(loyaltyTierId)
                    .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_TIER_NOT_FOUND_MESSAGE));
        }

        promo.setRequiredLoyaltyTier(tier);
        promotionRepository.save(promo);

        String message = (tier != null)
                ? "Loyalty tier " + tier.getTierName() + " assigned to promotion successfully"
                : "Loyalty tier removed from promotion";

        return ResponseEntity.ok(new ResponseObject(HTTP_OK, message, null));
    }

    /**
     * Helper method to build PromotionResponse from Promotion entity
     * Reduces code duplication and improves maintainability
     */
    private PromotionResponse buildPromotionResponse(Promotion promotion) {
        return PromotionResponse.builder()
                .promotionId(promotion.getPromotionId())
                .title(promotion.getTitle())
                .startDate(promotion.getStartDate())
                .endDate(promotion.getEndDate())
                .discountValue(promotion.getDiscountValue())
                .description(promotion.getDescription())
                .imageUrl(promotion.getImageUrl())
                .status(promotion.isStatus())
                .requiredLoyaltyTierName(
                        promotion.getRequiredLoyaltyTier() != null
                                ? promotion.getRequiredLoyaltyTier().getTierName()
                                : null)
                .build();
    }
}