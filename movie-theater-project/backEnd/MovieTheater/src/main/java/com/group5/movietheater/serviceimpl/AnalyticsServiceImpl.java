package com.group5.movietheater.serviceimpl;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import com.group5.movietheater.entity.Ticket;
import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.Movie;
import com.group5.movietheater.entity.BookingFoodItem;
import com.group5.movietheater.entity.BookingFoodCombo;
import com.group5.movietheater.entity.Coupon;
import com.group5.movietheater.entity.Promotion;
import com.group5.movietheater.entity.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.AnalyticsRequest;
import com.group5.movietheater.dto.request.CustomerOrderPatternRequest;
import com.group5.movietheater.dto.request.ProductPerformanceRequest;
import com.group5.movietheater.dto.response.AnalyticsResponse;
import com.group5.movietheater.dto.response.CustomerOrderPatternResponse;
import com.group5.movietheater.dto.response.ProductPerformanceResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.DiscountType;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.service.AnalyticsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    // Constants to avoid duplicate literals
    private static final String MOVIE_TYPE = "movie";
    private static final String FOOD_TYPE = "food";
    private static final String ALL_TYPE = "all";
    private static final String FOOD_ITEM_TYPE = "food_item";
    private static final String FOOD_COMBO_TYPE = "food_combo";
    private static final String SEPARATOR = " - ";
    private static final String DOUBLE_NEWLINE = "\n\n";
    private static final String HOUR_FORMAT = "%02d:00-%02d:00";

    private static final Locale DEFAULT_LOCALE = Locale.getDefault();
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);


    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HOUR_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public ResponseObject generateProductPerformanceReport(ProductPerformanceRequest request) {
        try {
            // Parse date range
            LocalDateTime startDateTime;
            LocalDateTime endDateTime;

            LocalDate startDate = LocalDate.parse(request.getDateRange().getStartDate(), DATE_FORMATTER);
            LocalDate endDate = LocalDate.parse(request.getDateRange().getEndDate(), DATE_FORMATTER);

            startDateTime = startDate.atStartOfDay();
            endDateTime = endDate.atTime(23, 59, 59);

            // Get all bookings in the date range
            List<Booking> allBookings = bookingRepository.findAllByBookingDateBetween(startDateTime, endDateTime);

            // Filter bookings by product name if provided
            if (request.getProductName() != null
                    && !request.getProductName().isBlank()) {
                String productName = request.getProductName().toLowerCase(DEFAULT_LOCALE).trim();
                allBookings = allBookings.stream()
                        .filter(booking -> filterBookingByProductName(booking, productName))
                        .toList();
            }

            // Get successful bookings (PAID)
            List<Booking> successfulBookings = allBookings.stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.PAID)
                    .toList();

            // Get canceled bookings (CANCELLED or EXPIRED)
            List<Booking> canceledBookings = allBookings.stream()
                    .filter(booking -> booking.getStatus() == BookingStatus.CANCELLED
                            || booking.getStatus() == BookingStatus.EXPIRED)
                    .toList();

            // Calculate product performance metrics
            Map<String, ProductPerformanceResponse.ProductPerformance> productPerformanceMap = new HashMap<>();

            processSuccessfulBookings(successfulBookings, productPerformanceMap);
            Map<String, Integer> canceledProductCounts = processCanceledBookings(canceledBookings);

            // Calculate return rate for each product
            calculateReturnRates(productPerformanceMap, canceledProductCounts);

            // Convert map to list and filter
            List<ProductPerformanceResponse.ProductPerformance> products =
                    filterAndSortProducts(productPerformanceMap, request.getProductName());

            boolean isSpecificProduct = isSpecificProductRequest(request.getProductName());

            List<ProductPerformanceResponse.ProductPerformance> topPerformers;
            List<ProductPerformanceResponse.ProductPerformance> bottomPerformers = new ArrayList<>();

            if (!isSpecificProduct && products.size() >= 2) {
                calculateProductScores(products);
                products.sort(Comparator.comparing(ProductPerformanceResponse.ProductPerformance::getScore).reversed());

                topPerformers = products.stream().limit(5).collect(Collectors.toList());
                bottomPerformers = products.stream()
                        .filter(p -> !topPerformers.contains(p))
                        .sorted(Comparator.comparing(ProductPerformanceResponse.ProductPerformance::getScore))
                        .limit(5)
                        .collect(Collectors.toList());
            } else {
                topPerformers = List.of();
            }

            // Build response
            ProductPerformanceResponse response = ProductPerformanceResponse.builder()
                    .period(startDate.format(DISPLAY_DATE_FORMATTER) + SEPARATOR + endDate.format(DISPLAY_DATE_FORMATTER))
                    .products(products)
                    .topPerformers(!isSpecificProduct ? topPerformers : null)
                    .bottomPerformers(!isSpecificProduct ? bottomPerformers : null)
                    .build();

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Product performance report generated successfully")
                    .data(response)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error generating product performance report: " + e.getMessage())
                    .build();
        }
    }

    private boolean filterBookingByProductName(Booking booking, String productName) {
        // Check if any ticket's movie name matches
        boolean movieMatch = booking.getTickets() != null && booking.getTickets().stream()
                .anyMatch(ticket -> ticket != null && ticket.getShowtimeDetail() != null && ticket.getShowtimeDetail().getShowtime() != null && ticket.getShowtimeDetail().getShowtime().getMovie() != null && ticket.getShowtimeDetail().getShowtime().getMovie().getTitle() != null && ticket.getShowtimeDetail().getShowtime().getMovie().getTitle().toLowerCase(DEFAULT_LOCALE).contains(productName));

        // Check if any food item name matches
        boolean foodItemMatch = booking.getFoodItems() != null && booking.getFoodItems().stream()
                .anyMatch(item -> item != null && item.getFoodItem() != null && item.getFoodItem().getName() != null && item.getFoodItem().getName().toLowerCase(DEFAULT_LOCALE).contains(productName));

        // Check if any food combo name matches
        boolean foodComboMatch = booking.getFoodCombos() != null && booking.getFoodCombos().stream()
                .anyMatch(combo -> combo != null && combo.getCombo() != null && combo.getCombo().getName() != null && combo.getCombo().getName().toLowerCase(DEFAULT_LOCALE).contains(productName));

        return movieMatch || foodItemMatch || foodComboMatch;
    }

    private void processSuccessfulBookings(List<Booking> successfulBookings,
                                           Map<String, ProductPerformanceResponse.ProductPerformance> productPerformanceMap) {

        for (Booking booking : successfulBookings) {
            processMovieTickets(booking, productPerformanceMap);
            processFoodItems(booking, productPerformanceMap);
            processFoodCombos(booking, productPerformanceMap);
        }
    }
    private ProductPerformanceResponse.ProductPerformance createProductPerformance(String productName, String productType) {
        return ProductPerformanceResponse.ProductPerformance.builder()
                .productName(productName)
                .productType(productType)
                .unitsSold(0)
                .revenue(BigDecimal.ZERO)
                .returnRate(BigDecimal.ZERO)
                .build();
    }

    private void processMovieTickets(Booking booking,
                                     Map<String, ProductPerformanceResponse.ProductPerformance> productPerformanceMap) {
        if (booking.getTickets() == null) {
            return;
        }
        for (Ticket ticket : booking.getTickets()) {
            Movie movie = ticket.getShowtimeDetail().getShowtime().getMovie();
            String movieName = movie.getTitle();
            ProductPerformanceResponse.ProductPerformance performance = productPerformanceMap.computeIfAbsent(
                    movieName + "_" + MOVIE_TYPE, k -> createProductPerformance(movieName, MOVIE_TYPE));
            performance.setUnitsSold(performance.getUnitsSold() + 1);
            BigDecimal ticketPrice = calculateDiscountedPrice(ticket.getPrice(), booking);
            performance.setRevenue(performance.getRevenue().add(ticketPrice));
        }
    }

    private void processFoodItems(Booking booking,
                                  Map<String, ProductPerformanceResponse.ProductPerformance> productPerformanceMap) {
        if (booking.getFoodItems() == null) {
            return;
        }
        for (BookingFoodItem foodItem : booking.getFoodItems()) {
            if (foodItem == null || foodItem.getFoodItem() == null || foodItem.getFoodItem().getName() == null || foodItem.getFoodItem().getPrice() == null || foodItem.getQuantity() <= 0) {
                continue;
            }
            String foodItemName = foodItem.getFoodItem().getName();
            ProductPerformanceResponse.ProductPerformance performance = productPerformanceMap.computeIfAbsent(
                    foodItemName + "_" + FOOD_ITEM_TYPE, k -> createProductPerformance(foodItemName, FOOD_ITEM_TYPE));
            performance.setUnitsSold(performance.getUnitsSold() + foodItem.getQuantity());
            BigDecimal unitPrice = calculateDiscountedPrice(foodItem.getFoodItem().getPrice(), booking);
            BigDecimal itemRevenue = unitPrice.multiply(BigDecimal.valueOf(foodItem.getQuantity()));
            performance.setRevenue(performance.getRevenue().add(itemRevenue));
        }
    }

    private void processFoodCombos(Booking booking,
                                   Map<String, ProductPerformanceResponse.ProductPerformance> productPerformanceMap) {
        if (booking.getFoodCombos() == null) {
            return;
        }
        for (BookingFoodCombo foodCombo : booking.getFoodCombos()) {
            if (foodCombo == null || foodCombo.getCombo() == null || foodCombo.getCombo().getName() == null || foodCombo.getCombo().getPrice() == null || foodCombo.getQuantity() <= 0) {
                continue;
            }
            String foodComboName = foodCombo.getCombo().getName();
            ProductPerformanceResponse.ProductPerformance performance = productPerformanceMap.computeIfAbsent(
                    foodComboName + "_" + FOOD_COMBO_TYPE, k -> createProductPerformance(foodComboName, FOOD_COMBO_TYPE));
            performance.setUnitsSold(performance.getUnitsSold() + foodCombo.getQuantity());
            BigDecimal comboPrice = calculateDiscountedPrice(foodCombo.getCombo().getPrice(), booking);
            BigDecimal comboRevenue = comboPrice.multiply(BigDecimal.valueOf(foodCombo.getQuantity()));
            performance.setRevenue(performance.getRevenue().add(comboRevenue));
        }
    }


    private BigDecimal calculateDiscountedPrice(BigDecimal originalPrice, Booking booking) {
        BigDecimal finalPrice = originalPrice;

        // Apply booking-level promotion if exists
        if (booking.getPromotion() != null && booking.getPromotion().getDiscountValue() != null) {
            BigDecimal discount;
            if (booking.getPromotion().getDiscountType() == DiscountType.PERCENTAGE) {
                discount = finalPrice.multiply(booking.getPromotion()
                        .getDiscountValue()
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            } else {
                discount = booking.getPromotion().getDiscountValue();
            }
            finalPrice = finalPrice.subtract(discount).max(BigDecimal.ZERO);
        }

        // Apply coupon if exists
        if (booking.getCoupon() != null && booking.getCoupon().getDiscountValue() != null) {
            BigDecimal discount = finalPrice.multiply(booking.getCoupon()
                    .getDiscountValue()
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            finalPrice = finalPrice.subtract(discount).max(BigDecimal.ZERO);
        }

        // Apply loyalty rank discount if applicable
        if (booking.getCustomerId() != null
                && booking.getUser() != null
                && booking.getUser().getCustomerLoyalty() != null
                && booking.getUser().getCustomerLoyalty().getCurrentTier() != null) {

            Double discountPercentage = booking.getUser()
                    .getCustomerLoyalty()
                    .getCurrentTier()
                    .getDiscountPercentage();
            if (discountPercentage != null && discountPercentage > 0) {
                BigDecimal loyaltyDiscount = finalPrice.multiply(BigDecimal.valueOf(discountPercentage)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
                finalPrice = finalPrice.subtract(loyaltyDiscount).max(BigDecimal.ZERO);
            }
        }

        return finalPrice;
    }

    private Map<String, Integer> processCanceledBookings(List<Booking> canceledBookings) {
        Map<String, Integer> canceledProductCounts = new HashMap<>();

        for (Booking booking : canceledBookings) {
            // Process movies
            if (booking.getTickets() != null) {
                for (Ticket ticket : booking.getTickets()) {
                    if (ticket == null || ticket.getShowtimeDetail() == null || ticket.getShowtimeDetail().getShowtime() == null || ticket.getShowtimeDetail().getShowtime().getMovie() == null || ticket.getShowtimeDetail().getShowtime().getMovie().getTitle() == null) {
                        continue;
                    }
                    String movieName = ticket.getShowtimeDetail().getShowtime().getMovie().getTitle();
                    String key = movieName + "_" + MOVIE_TYPE;
                    canceledProductCounts.put(key, canceledProductCounts.getOrDefault(key, 0) + 1);
                }
            }

            // Process food items
            if (booking.getFoodItems() != null) {
                for (BookingFoodItem foodItem : booking.getFoodItems()) {
                    if (foodItem == null || foodItem.getFoodItem() == null || foodItem.getFoodItem().getName() == null) {
                        continue;
                    }
                    String foodItemName = foodItem.getFoodItem().getName();
                    String key = foodItemName + "_" + FOOD_ITEM_TYPE;
                    canceledProductCounts.put(key, canceledProductCounts.getOrDefault(key, 0) + foodItem.getQuantity());
                }
            }

            // Process food combos
            if (booking.getFoodCombos() != null) {
                for (BookingFoodCombo foodCombo : booking.getFoodCombos()) {
                    if (foodCombo == null || foodCombo.getCombo() == null || foodCombo.getCombo().getName() == null) {
                        continue;
                    }
                    String foodComboName = foodCombo.getCombo().getName();
                    String key = foodComboName + "_" + FOOD_COMBO_TYPE;
                    canceledProductCounts.put(key, canceledProductCounts.getOrDefault(key, 0) + foodCombo.getQuantity());
                }
            }
        }

        return canceledProductCounts;
    }

    private void calculateReturnRates(Map<String, ProductPerformanceResponse.ProductPerformance> productPerformanceMap,
                                      Map<String, Integer> canceledProductCounts) {

        for (Map.Entry<String, ProductPerformanceResponse.ProductPerformance> entry : productPerformanceMap.entrySet()) {
            String key = entry.getKey();
            ProductPerformanceResponse.ProductPerformance performance = entry.getValue();

            int canceledCount = canceledProductCounts.getOrDefault(key, 0);
            int totalCount = performance.getUnitsSold() + canceledCount;

            if (totalCount > 0) {
                BigDecimal returnRate = BigDecimal.valueOf(canceledCount)
                        .divide(BigDecimal.valueOf(totalCount), 4, RoundingMode.HALF_UP)
                        .multiply(ONE_HUNDRED)
                        .setScale(2, RoundingMode.HALF_UP);

                performance.setReturnRate(returnRate);
            }
        }
    }

    private List<ProductPerformanceResponse.ProductPerformance> filterAndSortProducts(
            Map<String, ProductPerformanceResponse.ProductPerformance> productPerformanceMap, String productName) {

        List<ProductPerformanceResponse.ProductPerformance> products = new ArrayList<>(productPerformanceMap.values());

        // Filter products by name if provided and not "all"
        if (productName != null
                && !productName.isBlank()
                && !ALL_TYPE.equalsIgnoreCase(productName.trim())) {
            String productNameLower = productName.toLowerCase(DEFAULT_LOCALE).trim();
            products = products.stream()
                    .filter(product -> product.getProductName().toLowerCase(DEFAULT_LOCALE).contains(productNameLower))
                    .collect(Collectors.toList());
        }

        // Sort products by revenue (descending)
        products.sort(Comparator.comparing(ProductPerformanceResponse.ProductPerformance::getRevenue).reversed());

        return products;
    }

    private boolean isSpecificProductRequest(String productName) {
        return productName != null
                && !productName.isBlank()
                && !ALL_TYPE.equalsIgnoreCase(productName.trim());
    }

    private void calculateProductScores(List<ProductPerformanceResponse.ProductPerformance> products) {
        products.forEach(p -> {
            BigDecimal returnRateDecimal = p.getReturnRate().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal score = p.getRevenue().multiply(BigDecimal.ONE.subtract(returnRateDecimal));
            p.setScore(score);
        });
    }


    @Override
    public ResponseObject generateCustomerOrderPatternReport(CustomerOrderPatternRequest request) {
        try {
            LocalDateTime startDateTime;
            LocalDateTime endDateTime;

            LocalDate startDate = LocalDate.parse(request.getFilter().getDateRange().getStartDate(), DATE_FORMATTER);
            LocalDate endDate = LocalDate.parse(request.getFilter().getDateRange().getEndDate(), DATE_FORMATTER);

            startDateTime = startDate.atStartOfDay();
            endDateTime = endDate.atTime(23, 59, 59);

            List<Booking> bookings = bookingRepository.findAllByBookingDateBetweenAndStatus(
                    startDateTime, endDateTime, BookingStatus.PAID);

            String category = request.getFilter().getCategory();
            String categoryNormalized = category != null ? category.toLowerCase(DEFAULT_LOCALE) : ALL_TYPE;

            if (category != null && !ALL_TYPE.equals(categoryNormalized)) {
                bookings = filterBookingsByCategory(bookings, categoryNormalized);
            }

            Map<Long, List<Booking>> bookingsByCustomer = bookings.stream()
                    .filter(booking -> booking.getCustomerId() != null)
                    .collect(Collectors.groupingBy(Booking::getCustomerId));

            List<CustomerOrderPatternResponse> customerReports = generateCustomerReports(bookingsByCustomer, categoryNormalized);

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Customer order pattern report generated successfully")
                    .data(customerReports)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error generating customer order pattern report: " + e.getMessage())
                    .build();
        }
    }

    private List<Booking> filterBookingsByCategory(List<Booking> bookings, String categoryNormalized) {
        return bookings.stream()
                .filter(booking -> {
                    if (MOVIE_TYPE.equals(categoryNormalized)) {
                        return !booking.getTickets().isEmpty();
                    } else if (FOOD_TYPE.equals(categoryNormalized)) {
                        return !booking.getFoodItems().isEmpty() || !booking.getFoodCombos().isEmpty();
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    private List<CustomerOrderPatternResponse> generateCustomerReports(
            Map<Long, List<Booking>> bookingsByCustomer, String categoryNormalized) {

        List<CustomerOrderPatternResponse> customerReports = new ArrayList<>();

        for (Map.Entry<Long, List<Booking>> entry : bookingsByCustomer.entrySet()) {
            Long customerId = entry.getKey();
            List<Booking> customerBookings = entry.getValue();

            User customer = userRepository.findById(customerId).orElse(null);
            String customerName = customer != null ? customer.getFullName() : "Unknown";

            int totalOrders = customerBookings.size();

            BigDecimal totalValue = customerBookings.stream()
                    .map(booking -> calculateRevenueByType(booking, categoryNormalized))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal avgOrderValue = totalOrders > 0
                    ? totalValue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            LocalDateTime lastOrderDate = customerBookings.stream()
                    .map(Booking::getBookingDate)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

            CustomerOrderPatternResponse customerReport = CustomerOrderPatternResponse.builder()
                    .customerId(customerId.toString())
                    .name(customerName)
                    .totalOrders(totalOrders)
                    .avgOrderValue(avgOrderValue)
                    .lastOrderDate(lastOrderDate != null ? lastOrderDate : LocalDateTime.now())
                    .build();

            customerReports.add(customerReport);
        }

        return customerReports;
    }

    @Override
    public ResponseObject generateAnalytics(AnalyticsRequest request) {
        try {
            LocalDateTime startDateTime;
            LocalDateTime endDateTime;

            String filterLower = request.getFilter().toLowerCase(DEFAULT_LOCALE);
            switch (filterLower) {
                case "month":
                    YearMonth startMonth = YearMonth.parse(request.getDateRange().getStartDate(), MONTH_FORMATTER);
                    YearMonth endMonth = YearMonth.parse(request.getDateRange().getEndDate(), MONTH_FORMATTER);
                    startDateTime = startMonth.atDay(1).atStartOfDay();
                    endDateTime = endMonth.atEndOfMonth().atTime(23, 59, 59);
                    break;

                case "hour":
                    startDateTime = LocalDateTime.parse(request.getDateRange().getStartDate(), HOUR_FORMATTER);
                    endDateTime = LocalDateTime.parse(request.getDateRange().getEndDate(), HOUR_FORMATTER)
                            .withMinute(59)
                            .withSecond(59);
                    break;

                case "day":
                    LocalDate startDate = LocalDate.parse(request.getDateRange().getStartDate(), DATE_FORMATTER);
                    LocalDate endDate = LocalDate.parse(request.getDateRange().getEndDate(), DATE_FORMATTER);
                    startDateTime = startDate.atStartOfDay();
                    endDateTime = endDate.atTime(23, 59, 59);
                    break;

                default:
                    return ResponseObject.builder()
                            .statusCode(HttpStatus.BAD_REQUEST.value())
                            .message("Invalid filter type. Must be one of: 'day', 'hour', or 'month'.")
                            .build();
            }

            List<Booking> bookings = bookingRepository.findAllByBookingDateBetweenAndStatus(
                    startDateTime, endDateTime, BookingStatus.PAID);

            List<Booking> filteredBookings = filterBookingsByType(bookings, request.getType());

            AnalyticsResponse response;
            String typeNormalized = request.getType() != null ? request.getType().toLowerCase(DEFAULT_LOCALE) : ALL_TYPE;

            switch (filterLower) {
                case "hour":
                    response = generateHourlyAnalytics(filteredBookings, typeNormalized);
                    break;
                case "day":
                    response = generateDailyAnalytics(filteredBookings, startDateTime, endDateTime, typeNormalized);
                    break;
                case "month":
                    response = generateMonthlyAnalytics(filteredBookings, startDateTime, endDateTime, typeNormalized);
                    break;
                default:
                    return ResponseObject.builder()
                            .statusCode(HttpStatus.BAD_REQUEST.value())
                            .message("Invalid filter type. Must be 'hour', 'day', or 'month'.")
                            .build();
            }

            response.setType(request.getType());
            response.setFilter(request.getFilter());

            String periodDisplay = "month".equals(request.getFilter())
                    ? request.getDateRange().getStartDate() + SEPARATOR + request.getDateRange().getEndDate()
                    : startDateTime.format(DISPLAY_DATE_FORMATTER) + SEPARATOR + endDateTime.format(DISPLAY_DATE_FORMATTER);

            response.setPeriod(periodDisplay);

            return ResponseObject.builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("Analytics data generated successfully")
                    .data(response)
                    .build();

        } catch (Exception e) {
            return ResponseObject.builder()
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .message("Error generating analytics: " + e.getMessage())
                    .build();
        }
    }




    private List<Booking> filterBookingsByType(List<Booking> bookings, String type) {
        if (type == null) {
            return bookings;
        }

        String typeNormalized = type.toLowerCase(DEFAULT_LOCALE);
        if (ALL_TYPE.equals(typeNormalized)) {
            return bookings;
        }

        return bookings.stream()
                .filter(booking -> {
                    if (MOVIE_TYPE.equals(typeNormalized)) {
                        return !booking.getTickets().isEmpty();
                    } else if (FOOD_TYPE.equals(typeNormalized)) {
                        return !booking.getFoodItems().isEmpty() || !booking.getFoodCombos().isEmpty();
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    private BigDecimal calculateRevenueByType(Booking booking, String type) {
        if (booking == null || type == null || booking.getTotalPrice() == null) {
            return BigDecimal.ZERO;
        }

        String typeNormalized = type.toLowerCase(DEFAULT_LOCALE);
        BigDecimal totalRevenue = BigDecimal.ZERO;

        Promotion promotion = booking.getPromotion();
        Coupon coupon = booking.getCoupon();

        if (ALL_TYPE.equals(typeNormalized) || MOVIE_TYPE.equals(typeNormalized)) {
            totalRevenue = totalRevenue.add(calculateMovieRevenue(booking, promotion, coupon));
        }

        if (ALL_TYPE.equals(typeNormalized) || FOOD_TYPE.equals(typeNormalized)) {
            totalRevenue = totalRevenue.add(calculateFoodRevenue(booking, promotion, coupon));
        }

        return applyLoyaltyDiscount(totalRevenue, booking);
    }

    private BigDecimal calculateMovieRevenue(Booking booking, Promotion promotion, Coupon coupon) {
        BigDecimal movieRevenue = BigDecimal.ZERO;
        List<Ticket> tickets = booking.getTickets();

        if (tickets != null && !tickets.isEmpty()) {
            for (Ticket ticket : tickets) {
                if (ticket == null || ticket.getPrice() == null) {
                    continue;
                }

                BigDecimal ticketPrice = ticket.getPrice();
                ticketPrice = applyPromotionDiscount(ticketPrice, promotion);
                ticketPrice = applyCouponDiscount(ticketPrice, coupon);
                movieRevenue = movieRevenue.add(ticketPrice);
            }
        }

        return movieRevenue;
    }

    private BigDecimal calculateFoodRevenue(Booking booking, Promotion promotion, Coupon coupon) {
        BigDecimal foodRevenue = BigDecimal.ZERO;

        // Calculate food items revenue
        List<BookingFoodItem> foodItems = booking.getFoodItems();
        if (foodItems != null && !foodItems.isEmpty()) {
            for (BookingFoodItem item : foodItems) {
                if (item != null && item.getFoodItem() != null
                        && item.getFoodItem().getPrice() != null && item.getQuantity() > 0) {

                    BigDecimal unitPrice = item.getFoodItem().getPrice();
                    unitPrice = applyPromotionDiscount(unitPrice, promotion);
                    unitPrice = applyCouponDiscount(unitPrice, coupon);

                    BigDecimal itemRevenue = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                    foodRevenue = foodRevenue.add(itemRevenue);
                }
            }
        }

        // Calculate food combos revenue
        List<BookingFoodCombo> foodCombos = booking.getFoodCombos();
        if (foodCombos != null && !foodCombos.isEmpty()) {
            for (BookingFoodCombo combo : foodCombos) {
                if (combo != null && combo.getCombo() != null
                        && combo.getCombo().getPrice() != null && combo.getQuantity() > 0) {

                    BigDecimal comboPrice = combo.getCombo().getPrice();
                    comboPrice = applyPromotionDiscount(comboPrice, promotion);
                    comboPrice = applyCouponDiscount(comboPrice, coupon);

                    BigDecimal comboRevenue = comboPrice.multiply(BigDecimal.valueOf(combo.getQuantity()));
                    foodRevenue = foodRevenue.add(comboRevenue);
                }
            }
        }

        return foodRevenue;
    }

    private BigDecimal applyPromotionDiscount(BigDecimal price, Promotion promotion) {
        if (promotion != null && promotion.getDiscountValue() != null) {
            BigDecimal discount = DiscountType.PERCENTAGE.equals(promotion.getDiscountType())
                    ? price.multiply(promotion.getDiscountValue().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                    : promotion.getDiscountValue();
            return price.subtract(discount).max(BigDecimal.ZERO);
        }
        return price;
    }

    private BigDecimal applyCouponDiscount(BigDecimal price, Coupon coupon) {
        if (coupon != null && coupon.getDiscountValue() != null) {
            BigDecimal discount = price.multiply(coupon.getDiscountValue()
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            return price.subtract(discount).max(BigDecimal.ZERO);
        }
        return price;
    }

    private BigDecimal applyLoyaltyDiscount(BigDecimal totalRevenue, Booking booking) {
        if (booking.getCustomerId() != null && booking.getUser() != null
                && booking.getUser().getCustomerLoyalty() != null
                && booking.getUser().getCustomerLoyalty().getCurrentTier() != null) {

            Double discountPercentage = booking.getUser()
                    .getCustomerLoyalty()
                    .getCurrentTier()
                    .getDiscountPercentage();

            if (discountPercentage != null && discountPercentage > 0) {
                BigDecimal loyaltyDiscount = totalRevenue.multiply(BigDecimal.valueOf(discountPercentage)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
                return totalRevenue.subtract(loyaltyDiscount).max(BigDecimal.ZERO);
            }
        }
        return totalRevenue;
    }

    private AnalyticsResponse generateHourlyAnalytics(List<Booking> bookings, String type) {
        Map<Integer, List<Booking>> bookingsByHour = bookings.stream()
                .collect(Collectors.groupingBy(booking -> booking.getBookingDate().getHour()));

        List<AnalyticsResponse.TimeValuePair> orderVolume = new ArrayList<>();
        List<AnalyticsResponse.TimeValuePair> revenue = new ArrayList<>();

        for (int hour = 0; hour < 24; hour++) {
            List<Booking> hourlyBookings = bookingsByHour.getOrDefault(hour, Collections.emptyList());
            if (!hourlyBookings.isEmpty()) {
                String hourStr = String.format("%02d:00", hour);

                int count = hourlyBookings.size();
                AnalyticsResponse.TimeValuePair orderPair = AnalyticsResponse.TimeValuePair.builder()
                        .time(hourStr)
                        .value(count)
                        .build();
                orderVolume.add(orderPair);

                BigDecimal hourlyRevenue = hourlyBookings.stream()
                        .map(booking -> calculateRevenueByType(booking, type))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                AnalyticsResponse.TimeValuePair revenuePair = AnalyticsResponse.TimeValuePair.builder()
                        .time(hourStr)
                        .value(hourlyRevenue)
                        .build();
                revenue.add(revenuePair);
            }
        }

        orderVolume.sort(Comparator.comparing(AnalyticsResponse.TimeValuePair::getTime));
        revenue.sort(Comparator.comparing(AnalyticsResponse.TimeValuePair::getTime));

        List<String> peakPeriods = calculatePeakHours(bookingsByHour);
        List<String> slowPeriods = calculateSlowHours(bookingsByHour);

        int totalOrderVolume = bookings.size();
        BigDecimal totalRevenue = bookings.stream()
                .map(booking -> calculateRevenueByType(booking, type))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return AnalyticsResponse.builder()
                .data(AnalyticsResponse.AnalyticsData.builder()
                        .orderVolume(orderVolume)
                        .revenue(revenue)
                        .peakPeriods(peakPeriods)
                        .slowPeriods(slowPeriods)
                        .build())
                .totals(AnalyticsResponse.AnalyticsTotals.builder()
                        .orderVolume(totalOrderVolume)
                        .revenue(totalRevenue)
                        .build())
                .build();
    }

    private AnalyticsResponse generateDailyAnalytics(List<Booking> bookings,
                                                     LocalDateTime startDateTime, LocalDateTime endDateTime, String type) {

        Map<LocalDate, List<Booking>> bookingsByDay = bookings.stream()
                .collect(Collectors.groupingBy(booking -> booking.getBookingDate().toLocalDate()));

        List<AnalyticsResponse.TimeValuePair> orderVolume = new ArrayList<>();
        List<AnalyticsResponse.TimeValuePair> revenue = new ArrayList<>();

        LocalDate currentDate = startDateTime.toLocalDate();
        LocalDate endDate = endDateTime.toLocalDate();

        while (!currentDate.isAfter(endDate)) {
            List<Booking> dailyBookings = bookingsByDay.getOrDefault(currentDate, Collections.emptyList());
            String dateStr = currentDate.format(DATE_FORMATTER);

            int count = dailyBookings.size();
            AnalyticsResponse.TimeValuePair orderPair = AnalyticsResponse.TimeValuePair.builder()
                    .time(dateStr)
                    .value(count)
                    .build();
            orderVolume.add(orderPair);

            BigDecimal dailyRevenue = dailyBookings.stream()
                    .map(booking -> calculateRevenueByType(booking, type))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            AnalyticsResponse.TimeValuePair revenuePair = AnalyticsResponse.TimeValuePair.builder()
                    .time(dateStr)
                    .value(dailyRevenue)
                    .build();
            revenue.add(revenuePair);

            currentDate = currentDate.plusDays(1);
        }

        List<String> peakDays = calculatePeakDays(bookingsByDay);
        List<String> slowDays = calculateSlowDays(bookingsByDay);

        int totalOrderVolume = bookings.size();
        BigDecimal totalRevenue = bookings.stream()
                .map(booking -> calculateRevenueByType(booking, type))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return AnalyticsResponse.builder()
                .data(AnalyticsResponse.AnalyticsData.builder()
                        .orderVolume(orderVolume)
                        .revenue(revenue)
                        .peakPeriods(peakDays)
                        .slowPeriods(slowDays)
                        .build())
                .totals(AnalyticsResponse.AnalyticsTotals.builder()
                        .orderVolume(totalOrderVolume)
                        .revenue(totalRevenue)
                        .build())
                .build();
    }

    private AnalyticsResponse generateMonthlyAnalytics(List<Booking> bookings,
                                                       LocalDateTime startDateTime, LocalDateTime endDateTime, String type) {

        Map<YearMonth, List<Booking>> bookingsByMonth = bookings.stream()
                .collect(Collectors.groupingBy(booking -> YearMonth.of(
                        booking.getBookingDate().getYear(),
                        booking.getBookingDate().getMonth())));

        List<AnalyticsResponse.TimeValuePair> orderVolume = new ArrayList<>();
        List<AnalyticsResponse.TimeValuePair> revenue = new ArrayList<>();

        YearMonth currentMonth = YearMonth.from(startDateTime);
        YearMonth endMonth = YearMonth.from(endDateTime);

        while (!currentMonth.isAfter(endMonth)) {
            List<Booking> monthlyBookings = bookingsByMonth.getOrDefault(currentMonth, Collections.emptyList());
            String monthStr = currentMonth.format(MONTH_FORMATTER);

            int count = monthlyBookings.size();
            AnalyticsResponse.TimeValuePair orderPair = AnalyticsResponse.TimeValuePair.builder()
                    .time(monthStr)
                    .value(count)
                    .build();
            orderVolume.add(orderPair);

            BigDecimal monthlyRevenue = monthlyBookings.stream()
                    .map(booking -> calculateRevenueByType(booking, type))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            AnalyticsResponse.TimeValuePair revenuePair = AnalyticsResponse.TimeValuePair.builder()
                    .time(monthStr)
                    .value(monthlyRevenue)
                    .build();
            revenue.add(revenuePair);

            currentMonth = currentMonth.plusMonths(1);
        }

        List<String> peakMonths = calculatePeakMonths(bookingsByMonth);
        List<String> slowMonths = calculateSlowMonths(bookingsByMonth);

        int totalOrderVolume = bookings.size();
        BigDecimal totalRevenue = bookings.stream()
                .map(booking -> calculateRevenueByType(booking, type))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return AnalyticsResponse.builder()
                .data(AnalyticsResponse.AnalyticsData.builder()
                        .orderVolume(orderVolume)
                        .revenue(revenue)
                        .peakPeriods(peakMonths)
                        .slowPeriods(slowMonths)
                        .build())
                .totals(AnalyticsResponse.AnalyticsTotals.builder()
                        .orderVolume(totalOrderVolume)
                        .revenue(totalRevenue)
                        .build())
                .build();
    }

    private List<String> calculatePeakHours(Map<Integer, List<Booking>> bookingsByHour) {
        List<Map.Entry<Integer, List<Booking>>> sortedHours = bookingsByHour.entrySet().stream()
                .sorted(Map.Entry.<Integer, List<Booking>>comparingByValue(Comparator.comparingInt(List::size)).reversed())
                .collect(Collectors.toList());

        if (sortedHours.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> peakHours = findConsecutiveHours(sortedHours);

        List<String> peakPeriods = new ArrayList<>();
        if (!peakHours.isEmpty()) {
            Collections.sort(peakHours);
            int start = peakHours.get(0);
            int end = start;

            for (int i = 1; i < peakHours.size(); i++) {
                if (peakHours.get(i) == end + 1) {
                    end = peakHours.get(i);
                } else {
                    peakPeriods.add(String.format(HOUR_FORMAT, start, end + 1));
                    start = peakHours.get(i);
                    end = start;
                }
            }
            peakPeriods.add(String.format(HOUR_FORMAT, start, end + 1));
        }

        return peakPeriods;
    }

    private List<String> calculateSlowHours(Map<Integer, List<Booking>> bookingsByHour) {
        List<Map.Entry<Integer, List<Booking>>> sortedHours = bookingsByHour.entrySet().stream()
                .sorted(Map.Entry.<Integer, List<Booking>>comparingByValue(Comparator.comparingInt(List::size)))
                .collect(Collectors.toList());

        if (sortedHours.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> slowHours = findConsecutiveHours(sortedHours);

        List<String> slowPeriods = new ArrayList<>();
        if (!slowHours.isEmpty()) {
            Collections.sort(slowHours);
            int start = slowHours.get(0);
            int end = start;

            for (int i = 1; i < slowHours.size(); i++) {
                if (slowHours.get(i) == end + 1) {
                    end = slowHours.get(i);
                } else {
                    slowPeriods.add(String.format(HOUR_FORMAT, start, end + 1));
                    start = slowHours.get(i);
                    end = start;
                }
            }
            slowPeriods.add(String.format(HOUR_FORMAT, start, end + 1));
        }

        return slowPeriods;
    }

    private List<Integer> findConsecutiveHours(List<Map.Entry<Integer, List<Booking>>> sortedHours) {
        if (sortedHours.isEmpty()) {
            return Collections.emptyList();
        }

        int count = Math.min(3, sortedHours.size());
        return sortedHours.subList(0, count).stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private List<String> calculatePeakDays(Map<LocalDate, List<Booking>> bookingsByDay) {
        if (bookingsByDay.isEmpty()) {
            return Collections.emptyList();
        }

        Map.Entry<LocalDate, List<Booking>> peakDay = bookingsByDay.entrySet().stream()
                .max(Map.Entry.comparingByValue(Comparator.comparingInt(List::size)))
                .orElse(null);

        if (peakDay == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(peakDay.getKey().format(DATE_FORMATTER));
    }

    private List<String> calculateSlowDays(Map<LocalDate, List<Booking>> bookingsByDay) {
        if (bookingsByDay.isEmpty()) {
            return Collections.emptyList();
        }

        Map.Entry<LocalDate, List<Booking>> slowDay = bookingsByDay.entrySet().stream()
                .min(Map.Entry.comparingByValue(Comparator.comparingInt(List::size)))
                .orElse(null);

        if (slowDay == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(slowDay.getKey().format(DATE_FORMATTER));
    }

    private List<String> calculatePeakMonths(Map<YearMonth, List<Booking>> bookingsByMonth) {
        if (bookingsByMonth.isEmpty()) {
            return Collections.emptyList();
        }

        Map.Entry<YearMonth, List<Booking>> peakMonth = bookingsByMonth.entrySet().stream()
                .max(Map.Entry.comparingByValue(Comparator.comparingInt(List::size)))
                .orElse(null);

        if (peakMonth == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(peakMonth.getKey().format(MONTH_FORMATTER));
    }

    private List<String> calculateSlowMonths(Map<YearMonth, List<Booking>> bookingsByMonth) {
        if (bookingsByMonth.isEmpty()) {
            return Collections.emptyList();
        }

        Map.Entry<YearMonth, List<Booking>> slowMonth = bookingsByMonth.entrySet().stream()
                .min(Map.Entry.comparingByValue(Comparator.comparingInt(List::size)))
                .orElse(null);

        if (slowMonth == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(slowMonth.getKey().format(MONTH_FORMATTER));
    }
}

