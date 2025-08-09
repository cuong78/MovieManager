package com.group5.movietheater.dto.response;

import java.math.BigDecimal;
import java.util.List;

import com.group5.movietheater.enums.DiscountType;
import com.group5.movietheater.enums.SeatType;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingPreviewResponse {
    private String bookingId;
    private String movieName;
    private String screen;
    private String date; // from ShowtimeDetail.startTime
    private String time;
    private List<Seats> seats;
    private List<FoodItemPreview> foodItems;
    private List<FoodComboPreview> foodCombos;
    private BigDecimal totalPrice;
    private List<ApplicablePromotion> applicablePromotions;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Seats {
        private String seatId;
        private String seatNumber;
        private Enum<SeatType> type;
        private BigDecimal price;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FoodItemPreview {
        private Long id;
        private String name;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FoodComboPreview {
        private Long id;
        private String name;
        private String description;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ApplicablePromotion {
        private Long promotionId;
        private String title;
        private String description;
        private BigDecimal discountValue;
        private DiscountType discountType;
        private BigDecimal minimumOrderValue;
        private String startDate;
        private String endDate;
        private String requiredLoyaltyTier;
    }
}
