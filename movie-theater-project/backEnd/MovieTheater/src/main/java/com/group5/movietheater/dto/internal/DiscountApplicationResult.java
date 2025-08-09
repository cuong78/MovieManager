package com.group5.movietheater.dto.internal;

import com.group5.movietheater.entity.Coupon;
import com.group5.movietheater.entity.Promotion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DiscountApplicationResult {
    private Promotion promotion;
    private Coupon coupon;
}
