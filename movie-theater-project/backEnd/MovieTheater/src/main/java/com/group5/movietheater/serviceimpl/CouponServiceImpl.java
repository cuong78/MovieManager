package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.CouponRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Coupon;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.repository.CouponRepository;
import com.group5.movietheater.service.CouponService;
import com.group5.movietheater.utils.CouponUtils;
import java.util.Locale;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private static final int MIN_USAGE_LIMIT = 1;

    @Override
    @Transactional
    public ResponseEntity<ResponseObject> createCoupon(CouponRequest request) {
        // Fix: Use Locale.ROOT for toUpperCase()
        String code = request.getCode() == null || request.getCode().isBlank()
                ? generateUniqueCode()
                : request.getCode().toUpperCase(Locale.ROOT);

        if (couponRepository.existsByCode(code)) {
            throw new BadRequestException("Coupon code already exists: " + code);
        }

        if (request.getDiscountValue() == null || request.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Discount value must be greater than zero.");
        }

        if (request.getExpirationDate() != null && request.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Expiration date must be in the future.");
        }

        // Fix: Use constant instead of literal
        if (request.getUsageLimit() != null && request.getUsageLimit() < MIN_USAGE_LIMIT) {
            throw new BadRequestException("Usage limit must be at least 1.");
        }

        Coupon coupon = Coupon.builder()
                .name(request.getName())
                .code(code)
                .discountValue(request.getDiscountValue())
                .expirationDate(request.getExpirationDate())
                .usageLimit(request.getUsageLimit())
                .usageCount(0)
                .status(true)
                .build();

        couponRepository.save(coupon);

        return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), "Coupon created successfully.", coupon));
    }


    @Override
    public ResponseEntity<ResponseObject> toggleCouponStatus(Long couponId) {
        Coupon coupon =
                couponRepository.findById(couponId).orElseThrow(() -> new BadRequestException("Coupon not found"));

        boolean currentStatus = coupon.isStatus();
        coupon.setStatus(!currentStatus);
        couponRepository.save(coupon);

        return ResponseEntity.ok(
                new ResponseObject(HttpStatus.OK.value(), "Coupon status toggled to " + coupon.isStatus(), coupon));
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = CouponUtils.generateUniqueCode(8);
        } while (couponRepository.existsByCode(code));
        return code;
    }

    @Override
    @Transactional
    public ResponseEntity<ResponseObject> updateCoupon(Long couponId, CouponRequest request) {
        Coupon coupon =
                couponRepository.findById(couponId).orElseThrow(() -> new BadRequestException("Coupon not found"));

        if (request.getName() != null) {
            coupon.setName(request.getName());
        }

        if (request.getCode() != null && !request.getCode().isBlank()) {
            // Fix: Use Locale.ROOT for toUpperCase()
            String newCode = request.getCode().toUpperCase(Locale.ROOT);
            if (!newCode.equals(coupon.getCode()) && couponRepository.existsByCode(newCode)) {
                throw new BadRequestException("Coupon code already exists: " + newCode);
            }
            coupon.setCode(newCode);
        }

        if (request.getDiscountValue() != null) {
            if (request.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BadRequestException("Discount value must be greater than zero.");
            }
            coupon.setDiscountValue(request.getDiscountValue());
        }

        if (request.getExpirationDate() != null) {
            if (request.getExpirationDate().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Expiration date must be in the future.");
            }
            coupon.setExpirationDate(request.getExpirationDate());
        }

        if (request.getUsageLimit() != null) {
            // Fix: Use constant instead of literal
            if (request.getUsageLimit() < MIN_USAGE_LIMIT) {
                throw new BadRequestException("Usage limit must be at least 1.");
            }
            coupon.setUsageLimit(request.getUsageLimit());
        }

        couponRepository.save(coupon);

        return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), "Coupon updated successfully.", coupon));
    }

    @Override
    @Transactional
    public ResponseEntity<ResponseObject> deleteCoupon(Long id) {
        Coupon coupon = couponRepository.findById(id).orElseThrow(() -> new BadRequestException("Coupon not found"));

        couponRepository.delete(coupon);

        return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), "Coupon deleted successfully.", null));
    }

    @Override
    public ResponseEntity<ResponseObject> getAllCoupons(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Coupon> couponPage = couponRepository.findAll(pageable);

        return buildPagedResponse(couponPage, "All coupons");
    }

    @Override
    public ResponseEntity<ResponseObject> getAvailableCoupons(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime now = LocalDateTime.now();

        List<Coupon> allCoupons = couponRepository.findAll();

        List<Coupon> validCoupons = allCoupons.stream()
                .filter(coupon -> coupon.isStatus()
                        && (coupon.getExpirationDate() == null
                                || coupon.getExpirationDate().isAfter(now))
                        && (coupon.getUsageLimit() == null || coupon.getUsageCount() < coupon.getUsageLimit()))
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), validCoupons.size());
        List<Coupon> paged = validCoupons.subList(start, end);

        Page<Coupon> couponPage = new PageImpl<>(paged, pageable, validCoupons.size());

        return buildPagedResponse(couponPage, "Available coupons");
    }

    @Override
    public ResponseEntity<ResponseObject> getUnavailableCoupons(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime now = LocalDateTime.now();

        List<Coupon> allCoupons = couponRepository.findAll();
        List<Coupon> invalidCoupons = allCoupons.stream()
                .filter(coupon ->
                        !coupon.isStatus()
                                || coupon.getExpirationDate() != null && !coupon.getExpirationDate().isAfter(now)
                                || coupon.getUsageLimit() != null && coupon.getUsageCount() >= coupon.getUsageLimit())
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), invalidCoupons.size());
        List<Coupon> paged = invalidCoupons.subList(start, end);

        Page<Coupon> couponPage = new PageImpl<>(paged, pageable, invalidCoupons.size());

        return buildPagedResponse(couponPage, "Unavailable coupons");
    }

    @Override
    public ResponseEntity<ResponseObject> searchCoupons(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (keyword == null || keyword.isBlank()) {
            return getAllCoupons(page, size);
        }
        Page<Coupon> couponPage =
                couponRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(keyword, keyword, pageable);

        return buildPagedResponse(couponPage, "Search results for: " + keyword);
    }

    private <T> ResponseEntity<ResponseObject> buildPagedResponse(Page<T> page, String message) {
        Map<String, Object> responseData = Map.of(
                "Coupons", page.getContent(),
                "CouponCount", page.getTotalElements());

        return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), message, responseData));
    }

    @Override
    public ResponseEntity<ResponseObject> getCouponById(Long id) {
        Coupon coupon = couponRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));

        return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), "Coupon retrieved successfully", coupon));
    }

    @Override
    public ResponseEntity<ResponseObject> getCouponByCode(String code) {
        Coupon coupon = couponRepository
                .findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon code not found: " + code));

        if (!coupon.isStatus()) {
            throw new BadRequestException("Coupon is deactivated.");
        }
        if (coupon.getExpirationDate() != null && LocalDateTime.now().isAfter(coupon.getExpirationDate())) {
            throw new BadRequestException("Coupon has expired.");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon has reached its usage limit.");
        }

        return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), "Coupon retrieved successfully", coupon));
    }
}
