package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.FoodCombo;
import com.group5.movietheater.entity.FoodComboItem;
import com.group5.movietheater.entity.Ticket;
import com.group5.movietheater.entity.BookingFoodItem;
import com.group5.movietheater.entity.BookingFoodCombo;
import com.group5.movietheater.entity.Promotion;
import com.group5.movietheater.entity.Seat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.DashboardRequest;
import com.group5.movietheater.dto.request.RevenueRequest;
import com.group5.movietheater.dto.response.DashboardResponse;
import com.group5.movietheater.dto.response.PromotionUsageStats;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.RevenueReportResponse;

import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.DiscountType;
import com.group5.movietheater.enums.SeatType;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.PromotionRepository;
import com.group5.movietheater.service.DashboardService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j // Add logging support
public class DashboardServiceImpl implements DashboardService {

    // Constants to avoid duplicate literals
    private static final String PRODUCT_NAME_KEY = "productName";
    private static final String QUANTITY_SOLD_KEY = "quantitySold";
    private static final String TOTAL_REVENUE_KEY = "totalRevenue";
    private static final String UNIT_PRICE_KEY = "unitPrice";
    private static final String TICKET_SEAT_CATEGORY = "TicketSeat";
    private static final String FOOD_CATEGORY = "food";
    private static final String FULFILLED_STATUS = "fulfilled";
    private static final String CANCELLED_STATUS = "cancelled";
    private static final String TOTAL_REVENUE_SUMMARY_KEY = "totalRevenue";
    private static final String TOTAL_COUPON_DISCOUNT_KEY = "totalCouponDiscount";
    private static final String TOTAL_PROMOTION_DISCOUNT_KEY = "totalPromotionDiscount";

    private static final BigDecimal VIP_MULTIPLIER = BigDecimal.valueOf(1.3);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BookingRepository bookingRepository;
    private final PromotionRepository promotionRepository;

    private void validateRequest(RevenueRequest request) {
        if (request.getMonth() == null || request.getYear() == null) {
            throw new IllegalArgumentException("Month and year must be provided");
        }
        if (request.getMonth() < 1 || request.getMonth() > 12) {
            throw new IllegalArgumentException("Invalid month. Month must be between 1-12");
        }
    }

    private LocalDate[] getMonthRange(RevenueRequest request) {
        LocalDate startDate = LocalDate.of(request.getYear(), request.getMonth(), 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return new LocalDate[] {startDate, endDate};
    }

    @Override
    public ResponseObject getDashboardStats(RevenueRequest request) {
        validateRequest(request);
        LocalDate[] range = getMonthRange(request);
        LocalDateTime from = range[0].atStartOfDay();
        LocalDateTime to = range[1].atTime(23, 59, 59);

        List<Booking> bookings = bookingRepository.findAllByBookingDateBetween(from, to);

        int totalOrders = bookings.size();
        // Fix: One declaration per line
        int paid = 0;
        int cancelled = 0;

        Map<String, Integer> ordersByCategory = new HashMap<>();
        Map<LocalDate, Long> ordersPerDay = bookings.stream()
                .collect(Collectors.groupingBy(b -> b.getBookingDate().toLocalDate(), Collectors.counting()));

        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.PAID) paid++;
            if (booking.getStatus() == BookingStatus.CANCELLED) cancelled++;
            if (booking.getStatus() == BookingStatus.EXPIRED) cancelled++;
            if (!booking.getTickets().isEmpty()) {
                ordersByCategory.merge(TICKET_SEAT_CATEGORY, 1, Integer::sum);
            }
            int foodItemQuantity = booking.getFoodItems().stream()
                    .mapToInt(BookingFoodItem::getQuantity)
                    .sum();

            int foodComboItemsCount = booking.getFoodCombos().stream()
                    .mapToInt(comboBooking -> {
                        FoodCombo combo = comboBooking.getCombo();
                        int comboQuantity = comboBooking.getQuantity();
                        // Tính tổng số foodItem trong combo
                        int itemsInCombo = combo.getItems().stream()
                                .mapToInt(FoodComboItem::getQuantity)
                                .sum();
                        return comboQuantity * itemsInCombo;
                    })
                    .sum();

            ordersByCategory.merge(FOOD_CATEGORY, foodItemQuantity + foodComboItemsCount, Integer::sum);
        }

        DashboardResponse dashboardResponse = DashboardResponse.builder()
                .totalOrders(totalOrders)
                .ordersByCategory(ordersByCategory)
                .statusDistribution(Map.of(FULFILLED_STATUS, paid, CANCELLED_STATUS, cancelled))
                .ordersPerDay(ordersPerDay)
                .build();

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Dashboard statistics retrieved successfully")
                .data(dashboardResponse)
                .build();
    }

    @Override
    public ResponseObject generateRevenueReport(RevenueRequest request) {
        validateRequest(request);
        LocalDate[] range = getMonthRange(request);
        LocalDateTime from = range[0].atStartOfDay();
        LocalDateTime to = range[1].atTime(23, 59, 59);

        List<Booking> bookings = bookingRepository.findAllByBookingDateBetweenAndStatus(from, to, BookingStatus.PAID);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        Map<String, BigDecimal> revenueByProduct = new HashMap<>();
        List<Map<String, Object>> reportDetails = new ArrayList<>();

        for (Booking booking : bookings) {
            BigDecimal bookingTotalPrice = BigDecimal.ZERO;

            for (Ticket ticket : booking.getTickets()) {
                String movieVersion = ticket.getShowtimeDetail()
                        .getShowtime()
                        .getMovie()
                        .getVersion()
                        .toString();
                BigDecimal ticketPrice = ticket.getPrice();

                // Calculate discounts using helper method
                ticketPrice = applyDiscountsToPrice(ticketPrice, booking);

                revenueByProduct.merge(movieVersion, ticketPrice, BigDecimal::add);

                // Use helper method to avoid object instantiation in loops
                updateOrAddReportDetail(reportDetails, movieVersion, 1, ticket.getPrice(), ticketPrice);

                bookingTotalPrice = bookingTotalPrice.add(ticketPrice);
            }

            for (BookingFoodItem foodItem : booking.getFoodItems()) {
                String productName = foodItem.getFoodItem().getName();
                BigDecimal unitPrice = foodItem.getFoodItem().getPrice();

                // Calculate discounts
                unitPrice = applyDiscountsToPrice(unitPrice, booking);

                BigDecimal totalFoodRevenue = unitPrice.multiply(BigDecimal.valueOf(foodItem.getQuantity()));

                // Apply loyalty discount to total food revenue
                totalFoodRevenue = applyLoyaltyDiscount(totalFoodRevenue, booking);

                revenueByProduct.merge(productName, totalFoodRevenue, BigDecimal::add);

                // Use helper method
                updateOrAddReportDetail(reportDetails, productName, foodItem.getQuantity(),
                        foodItem.getFoodItem().getPrice(), totalFoodRevenue);

                bookingTotalPrice = bookingTotalPrice.add(totalFoodRevenue);
            }

            for (BookingFoodCombo foodCombo : booking.getFoodCombos()) {
                String comboNames = foodCombo.getCombo().getItems().stream()
                        .map(i -> i.getFoodItem().getName())
                        .collect(Collectors.joining(", "));

                BigDecimal totalComboRevenue =
                        foodCombo.getCombo().getPrice().multiply(BigDecimal.valueOf(foodCombo.getQuantity()));

                // Apply discounts
                totalComboRevenue = applyDiscountsToPrice(totalComboRevenue, booking);
                totalComboRevenue = applyLoyaltyDiscount(totalComboRevenue, booking);

                revenueByProduct.merge(comboNames, totalComboRevenue, BigDecimal::add);

                // Use helper method
                updateOrAddReportDetail(reportDetails, comboNames, foodCombo.getQuantity(),
                        foodCombo.getCombo().getPrice(), totalComboRevenue);

                bookingTotalPrice = bookingTotalPrice.add(totalComboRevenue);
            }

            totalRevenue = totalRevenue.add(bookingTotalPrice);
        }

        // Calculate total discounts
        BigDecimal totalCouponDiscount = calculateTotalCouponDiscount(bookings);
        BigDecimal totalPromotionDiscount = calculateTotalPromotionDiscount(bookings);

        Map<String, BigDecimal> summary = new HashMap<>();
        summary.put(TOTAL_REVENUE_SUMMARY_KEY, totalRevenue);
        summary.put(TOTAL_COUPON_DISCOUNT_KEY, totalCouponDiscount);
        summary.put(TOTAL_PROMOTION_DISCOUNT_KEY, totalPromotionDiscount);

        RevenueReportResponse response = RevenueReportResponse.builder()
                .summary(summary)
                .details(reportDetails)
                .build();

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Revenue report generated successfully")
                .data(response)
                .build();
    }

    @Override
    public ResponseObject generateRevenueReportDateRange(DashboardRequest request) {
        LocalDateTime from = request.getStartDate().atStartOfDay();
        LocalDateTime to = request.getEndDate().atTime(23, 59);

        List<Booking> bookings = bookingRepository.findAllByBookingDateBetweenAndStatus(from, to, BookingStatus.PAID);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        Map<String, BigDecimal> revenueByProduct = new HashMap<>();
        List<Map<String, Object>> reportDetails = new ArrayList<>();

        for (Booking booking : bookings) {
            BigDecimal bookingTotalPrice = BigDecimal.ZERO;

            for (Ticket ticket : booking.getTickets()) {
                String movieVersion = ticket.getShowtimeDetail()
                        .getShowtime()
                        .getMovie()
                        .getVersion()
                        .toString();
                BigDecimal ticketPrice = ticket.getPrice();

                // Apply discounts
                ticketPrice = applyDiscountsToPrice(ticketPrice, booking);
                ticketPrice = applyLoyaltyDiscount(ticketPrice, booking);

                revenueByProduct.merge(movieVersion, ticketPrice, BigDecimal::add);

                updateOrAddReportDetail(reportDetails, movieVersion, 1, ticket.getPrice(), ticketPrice);

                bookingTotalPrice = bookingTotalPrice.add(ticketPrice);
            }

            for (BookingFoodItem foodItem : booking.getFoodItems()) {
                String productName = foodItem.getFoodItem().getName();
                BigDecimal unitPrice = foodItem.getFoodItem().getPrice();

                unitPrice = applyDiscountsToPrice(unitPrice, booking);

                BigDecimal totalFoodRevenue = unitPrice.multiply(BigDecimal.valueOf(foodItem.getQuantity()));
                totalFoodRevenue = applyLoyaltyDiscount(totalFoodRevenue, booking);

                revenueByProduct.merge(productName, totalFoodRevenue, BigDecimal::add);

                updateOrAddReportDetail(reportDetails, productName, foodItem.getQuantity(),
                        foodItem.getFoodItem().getPrice(), totalFoodRevenue);

                bookingTotalPrice = bookingTotalPrice.add(totalFoodRevenue);
            }

            for (BookingFoodCombo foodCombo : booking.getFoodCombos()) {
                String comboNames = foodCombo.getCombo().getItems().stream()
                        .map(i -> i.getFoodItem().getName())
                        .collect(Collectors.joining(", "));

                BigDecimal totalComboRevenue =
                        foodCombo.getCombo().getPrice().multiply(BigDecimal.valueOf(foodCombo.getQuantity()));

                totalComboRevenue = applyDiscountsToPrice(totalComboRevenue, booking);
                totalComboRevenue = applyLoyaltyDiscount(totalComboRevenue, booking);

                revenueByProduct.merge(comboNames, totalComboRevenue, BigDecimal::add);

                updateOrAddReportDetail(reportDetails, comboNames, foodCombo.getQuantity(),
                        foodCombo.getCombo().getPrice(), totalComboRevenue);

                bookingTotalPrice = bookingTotalPrice.add(totalComboRevenue);
            }

            totalRevenue = totalRevenue.add(bookingTotalPrice);
        }

        BigDecimal totalCouponDiscount = calculateTotalCouponDiscount(bookings);
        BigDecimal totalPromotionDiscount = calculateTotalPromotionDiscount(bookings);

        Map<String, BigDecimal> summary = new HashMap<>();
        summary.put(TOTAL_REVENUE_SUMMARY_KEY, totalRevenue);
        summary.put(TOTAL_COUPON_DISCOUNT_KEY, totalCouponDiscount);
        summary.put(TOTAL_PROMOTION_DISCOUNT_KEY, totalPromotionDiscount);

        RevenueReportResponse response = RevenueReportResponse.builder()
                .summary(summary)
                .details(reportDetails)
                .build();

        return ResponseObject.builder()
                .statusCode(HttpStatus.OK.value())
                .message("Revenue report generated successfully")
                .data(response)
                .build();
    }

    @Override
    public List<PromotionUsageStats> getPromotionUsageStats(LocalDateTime startDate, LocalDateTime endDate) {
        List<Promotion> promotions = promotionRepository.findAll();

        List<Booking> bookings = bookingRepository.findByStatusInAndPromotionIsNotNullAndBookingDateBetween(
                List.of(BookingStatus.PAID, BookingStatus.USED), startDate, endDate);

        Map<Long, List<Booking>> bookingsByPromotion = bookings.stream()
                .collect(Collectors.groupingBy(b -> b.getPromotion().getPromotionId()));

        List<PromotionUsageStats> statsList = new ArrayList<>();

        for (Promotion promo : promotions) {
            List<Booking> promoBookings = bookingsByPromotion.getOrDefault(promo.getPromotionId(), List.of());

            int timesUsed = promoBookings.size();
            BigDecimal totalDiscounted = BigDecimal.ZERO;
            BigDecimal totalRevenue = BigDecimal.ZERO;

            for (Booking booking : promoBookings) {
                BigDecimal totalTicketPrice = BigDecimal.ZERO;

                // Fix: Replace System.out.println with proper logging
                if (log.isDebugEnabled()) {
                    log.debug("====== Booking ID: {} ======", booking.getBookingId());
                    log.debug("Promotion: {} ({}%)", promo.getTitle(), promo.getDiscountValue());
                    log.debug("Ticket count: {}", booking.getTickets().size());
                }

                for (Ticket ticket : booking.getTickets()) {
                    BigDecimal basePrice = ticket.getShowtimeDetail().getBasePrice();
                    BigDecimal seatPrice = calculateSeatPrice(ticket.getSeat(), basePrice);
                    totalTicketPrice = totalTicketPrice.add(seatPrice);

                    if (log.isDebugEnabled()) {
                        log.debug("  - Seat ID: {}", ticket.getSeat().getId());
                        log.debug("  - Seat Type: {}", ticket.getSeat().getType());
                        log.debug("  - Base Price: {}", basePrice);
                        log.debug("  - Final Seat Price: {}", seatPrice);
                    }
                }

                if (log.isDebugEnabled()) {
                    log.debug(">> Total ticket price: {}", totalTicketPrice);
                }

                BigDecimal discountAmount = totalTicketPrice
                        .multiply(promo.getDiscountValue().divide(HUNDRED, 4, RoundingMode.HALF_UP))
                        .setScale(0, RoundingMode.HALF_UP);

                BigDecimal revenueAfterDiscount = totalTicketPrice.subtract(discountAmount);

                if (log.isDebugEnabled()) {
                    log.debug(">> Discount applied: {}", discountAmount);
                    log.debug(">> Revenue after discount: {}", revenueAfterDiscount);
                    log.debug("----------------------------------------");
                }

                totalDiscounted = totalDiscounted.add(discountAmount);
                totalRevenue = totalRevenue.add(revenueAfterDiscount);
            }

            if (timesUsed > 0) {
                statsList.add(PromotionUsageStats.builder()
                        .promotionId(promo.getPromotionId())
                        .promotionName(promo.getTitle())
                        .timesUsed(timesUsed)
                        .totalDiscounted(totalDiscounted)
                        .totalRevenue(totalRevenue)
                        .build());
            }
        }

        return statsList;
    }

    // Helper methods to avoid object instantiation in loops and reduce code duplication

    /**
     * Helper method to update existing report detail or add new one
     * Fixes: AvoidInstantiatingObjectsInLoops
     */
    private void updateOrAddReportDetail(List<Map<String, Object>> reportDetails,
                                         String productName, int quantity,
                                         BigDecimal unitPrice, BigDecimal totalRevenue) {
        Optional<Map<String, Object>> existingDetail = reportDetails.stream()
                .filter(d -> productName.equals(d.get(PRODUCT_NAME_KEY)))
                .findFirst();

        if (existingDetail.isPresent()) {
            Map<String, Object> detail = existingDetail.get();
            detail.put(QUANTITY_SOLD_KEY, (int) detail.get(QUANTITY_SOLD_KEY) + quantity);
            detail.put(TOTAL_REVENUE_KEY, ((BigDecimal) detail.get(TOTAL_REVENUE_KEY)).add(totalRevenue));
        } else {
            Map<String, Object> detail = new HashMap<>();
            detail.put(PRODUCT_NAME_KEY, productName);
            detail.put(QUANTITY_SOLD_KEY, quantity);
            detail.put(UNIT_PRICE_KEY, unitPrice);
            detail.put(TOTAL_REVENUE_KEY, totalRevenue);
            reportDetails.add(detail);
        }
    }

    /**
     * Apply promotion and coupon discounts to a price
     * Fixes: UnusedAssignment and code duplication
     */
    private BigDecimal applyDiscountsToPrice(BigDecimal price, Booking booking) {
        BigDecimal discountedPrice = price;

        // Apply promotion discount
        if (booking.getPromotion() != null && booking.getPromotion().getDiscountValue() != null) {
            BigDecimal discount = booking.getPromotion().getDiscountType() == DiscountType.PERCENTAGE
                    ? price.multiply(booking.getPromotion()
                    .getDiscountValue()
                    .divide(HUNDRED, 2, RoundingMode.HALF_UP))
                    : booking.getPromotion().getDiscountValue();
            discountedPrice = discountedPrice.subtract(discount).max(BigDecimal.ZERO);
        }

        // Apply coupon discount
        if (booking.getCoupon() != null && booking.getCoupon().getDiscountValue() != null) {
            BigDecimal discount = discountedPrice.multiply(booking.getCoupon()
                    .getDiscountValue()
                    .divide(HUNDRED, 2, RoundingMode.HALF_UP));
            discountedPrice = discountedPrice.subtract(discount).max(BigDecimal.ZERO);
        }

        return discountedPrice;
    }

    /**
     * Apply loyalty discount to a price
     * Fixes: UnusedAssignment
     */
    private BigDecimal applyLoyaltyDiscount(BigDecimal price, Booking booking) {
        if (booking.getUser() != null
                && booking.getUser().getCustomerLoyalty() != null
                && booking.getUser().getCustomerLoyalty().getCurrentTier() != null) {
            Double loyaltyPercent = booking.getUser()
                    .getCustomerLoyalty()
                    .getCurrentTier()
                    .getDiscountPercentage();
            if (loyaltyPercent != null && loyaltyPercent > 0) {
                BigDecimal loyaltyDiscount = price.multiply(BigDecimal.valueOf(loyaltyPercent)
                        .divide(HUNDRED, 2, RoundingMode.HALF_UP));
                return price.subtract(loyaltyDiscount).max(BigDecimal.ZERO);
            }
        }
        return price;
    }

    /**
     * Calculate total coupon discount for all bookings
     */
    private BigDecimal calculateTotalCouponDiscount(List<Booking> bookings) {
        BigDecimal totalCouponDiscount = BigDecimal.ZERO;
        for (Booking booking : bookings) {
            if (booking.getCoupon() != null && booking.getCoupon().getDiscountValue() != null) {
                BigDecimal bookingDiscount = BigDecimal.ZERO;
                for (Ticket ticket : booking.getTickets()) {
                    BigDecimal ticketPrice = ticket.getPrice();
                    BigDecimal couponDiscount = ticketPrice.multiply(booking.getCoupon()
                            .getDiscountValue()
                            .divide(HUNDRED, 2, RoundingMode.HALF_UP));
                    bookingDiscount = bookingDiscount.add(couponDiscount);
                }
                totalCouponDiscount = totalCouponDiscount.add(bookingDiscount);
            }
        }
        return totalCouponDiscount;
    }

    /**
     * Calculate total promotion discount for all bookings
     */
    private BigDecimal calculateTotalPromotionDiscount(List<Booking> bookings) {
        BigDecimal totalPromotionDiscount = BigDecimal.ZERO;
        for (Booking booking : bookings) {
            Promotion promotion = booking.getPromotion();
            if (promotion != null && promotion.getDiscountValue() != null) {
                BigDecimal bookingDiscount = BigDecimal.ZERO;
                List<Ticket> tickets = booking.getTickets();
                if (promotion.getDiscountType() == DiscountType.PERCENTAGE) {
                    for (Ticket ticket : tickets) {
                        BigDecimal ticketPrice = ticket.getPrice();
                        BigDecimal discount = ticketPrice
                                .multiply(promotion.getDiscountValue())
                                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
                        bookingDiscount = bookingDiscount.add(discount);
                    }
                } else if (promotion.getDiscountType() == DiscountType.FIXED) {
                    BigDecimal totalTicketPrice =
                            tickets.stream().map(Ticket::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                    bookingDiscount = promotion.getDiscountValue().min(totalTicketPrice);
                }
                totalPromotionDiscount = totalPromotionDiscount.add(bookingDiscount);
            }
        }
        return totalPromotionDiscount;
    }

    private BigDecimal calculateSeatPrice(Seat seat, BigDecimal basePrice) {
        return seat.getType() == SeatType.VIP ? basePrice.multiply(VIP_MULTIPLIER) : basePrice;
    }
}