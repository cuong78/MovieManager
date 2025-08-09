package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.RevenueRequest;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.DiscountType;
import com.group5.movietheater.enums.SeatType;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.PromotionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DashboardServiceImplTest {
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PromotionRepository promotionRepository;

    @InjectMocks
    private DashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new DashboardServiceImpl(bookingRepository, promotionRepository);
    }

    @Test
    void testValidateRequest_Valid() throws Exception {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(5);
        req.setYear(2024);
        invokeValidateRequest(req); // Không ném exception
    }

    @Test
    void testValidateRequest_MissingMonth() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(null);
        req.setYear(2024);
        Exception ex = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> invokeValidateRequest(req));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(ex.getCause().getMessage().contains("Month"));
    }

    @Test
    void testValidateRequest_MissingYear() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(5);
        req.setYear(null);
        Exception ex = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> invokeValidateRequest(req));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(ex.getCause().getMessage().contains("Month"));
    }

    @Test
    void testValidateRequest_InvalidMonth() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(13);
        req.setYear(2024);
        Exception ex = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> invokeValidateRequest(req));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(ex.getCause().getMessage().contains("Invalid month"));
    }

    @Test
    void testGetMonthRange() throws Exception {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(2);
        req.setYear(2024);
        LocalDate[] range = invokeGetMonthRange(req);
        assertEquals(LocalDate.of(2024,2,1), range[0]);
        assertEquals(LocalDate.of(2024,2,29), range[1]);
    }

    @Test
    void testCalculateSeatPrice_NormalAndVIP() throws Exception {
        Seat seatNormal = mock(Seat.class);
        when(seatNormal.getType()).thenReturn(SeatType.NORMAL);
        Seat seatVIP = mock(Seat.class);
        when(seatVIP.getType()).thenReturn(SeatType.VIP);
        BigDecimal base = new BigDecimal("100000");
        BigDecimal priceNormal = invokeCalculateSeatPrice(seatNormal, base);
        BigDecimal priceVIP = invokeCalculateSeatPrice(seatVIP, base);
        assertEquals(base, priceNormal);
        assertEquals(base.multiply(new BigDecimal("1.3")), priceVIP);
    }

    @Test
    void testApplyDiscountsToPrice_PercentageAndFixed() throws Exception {
        Booking booking = mock(Booking.class);
        Promotion promo = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(1L)
                .title("Promo1")
                .discountType(DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .build();
        when(booking.getPromotion()).thenReturn(promo);
        when(booking.getCoupon()).thenReturn(null);
        BigDecimal price = invokeApplyDiscountsToPrice(new BigDecimal("100"), booking);
        assertEquals(0, price.compareTo(new BigDecimal("90.00")));
        // Fixed
        Promotion promo2 = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(2L)
                .title("Promo2")
                .discountType(DiscountType.FIXED)
                .discountValue(new BigDecimal("20"))
                .build();
        when(booking.getPromotion()).thenReturn(promo2);
        price = invokeApplyDiscountsToPrice(new BigDecimal("100"), booking);
        assertEquals(0, price.compareTo(new BigDecimal("80.00")));
    }

    @Test
    void testApplyDiscountsToPrice_WithCoupon() throws Exception {
        Booking booking = mock(Booking.class);
        Promotion promo = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(1L)
                .title("Promo1")
                .discountType(DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .build();
        when(booking.getPromotion()).thenReturn(promo);
        Coupon coupon = mock(Coupon.class);
        when(coupon.getDiscountValue()).thenReturn(new BigDecimal("10"));
        when(booking.getCoupon()).thenReturn(coupon);
        BigDecimal price = invokeApplyDiscountsToPrice(new BigDecimal("100"), booking);
        assertEquals(0, price.compareTo(new BigDecimal("81.00")));
    }

    @Test
    void testApplyLoyaltyDiscount() throws Exception {
        Booking booking = mock(Booking.class);
        User user = mock(User.class);
        CustomerLoyalty loyalty = mock(CustomerLoyalty.class);
        LoyaltyTier tier = mock(LoyaltyTier.class);
        when(tier.getDiscountPercentage()).thenReturn(10.0);
        when(loyalty.getCurrentTier()).thenReturn(tier);
        when(user.getCustomerLoyalty()).thenReturn(loyalty);
        when(booking.getUser()).thenReturn(user);
        BigDecimal price = invokeApplyLoyaltyDiscount(new BigDecimal("100"), booking);
        assertEquals(new BigDecimal("90.00"), price);
    }

    @Test
    void testUpdateOrAddReportDetail() throws Exception {
        List<Map<String, Object>> details = new ArrayList<>();
        invokeUpdateOrAddReportDetail(details, "A", 2, new BigDecimal("10"), new BigDecimal("20"));
        assertEquals(1, details.size());
        invokeUpdateOrAddReportDetail(details, "A", 3, new BigDecimal("10"), new BigDecimal("30"));
        assertEquals(1, details.size());
        assertEquals(5, details.get(0).get("quantitySold"));
        assertEquals(new BigDecimal("50"), details.get(0).get("totalRevenue"));
    }

    @Test
    void testGetDashboardStats_Empty() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(1);
        req.setYear(2024);
        when(bookingRepository.findAllByBookingDateBetween(any(), any())).thenReturn(List.of());
        var resp = service.getDashboardStats(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    @Test
    void testGetDashboardStats_Full() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(1);
        req.setYear(2024);
        Booking booking = mock(Booking.class);
        when(booking.getStatus()).thenReturn(BookingStatus.PAID);
        when(booking.getTickets()).thenReturn(List.of(mock(Ticket.class)));
        BookingFoodItem foodItem = mock(BookingFoodItem.class);
        when(foodItem.getQuantity()).thenReturn(2);
        when(booking.getFoodItems()).thenReturn(List.of(foodItem));
        BookingFoodCombo combo = mock(BookingFoodCombo.class);
        FoodCombo foodCombo = mock(FoodCombo.class);
        FoodComboItem comboItem = mock(FoodComboItem.class);
        when(comboItem.getQuantity()).thenReturn(3);
        when(foodCombo.getItems()).thenReturn(List.of(comboItem));
        when(combo.getCombo()).thenReturn(foodCombo);
        when(combo.getQuantity()).thenReturn(1);
        when(booking.getFoodCombos()).thenReturn(List.of(combo));
        when(booking.getBookingDate()).thenReturn(java.time.LocalDateTime.of(2024,1,2,10,0));
        when(bookingRepository.findAllByBookingDateBetween(any(), any())).thenReturn(List.of(booking));
        var resp = service.getDashboardStats(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    @Test
    void testGenerateRevenueReport_Empty() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(1);
        req.setYear(2024);
        when(bookingRepository.findAllByBookingDateBetweenAndStatus(any(), any(), any())).thenReturn(List.of());
        var resp = service.generateRevenueReport(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    @Test
    void testGenerateRevenueReport_Full() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(1);
        req.setYear(2024);
        Booking booking = mock(Booking.class);
        Ticket ticket = mock(Ticket.class);
        when(ticket.getPrice()).thenReturn(new BigDecimal("100"));
        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        Showtime showtime = mock(Showtime.class);
        Movie movie = mock(Movie.class);
        when(movie.getVersion()).thenReturn(com.group5.movietheater.enums.MovieVersion._2D);
        when(showtime.getMovie()).thenReturn(movie);
        when(showtimeDetail.getShowtime()).thenReturn(showtime);
        when(ticket.getShowtimeDetail()).thenReturn(showtimeDetail);
        when(booking.getTickets()).thenReturn(List.of(ticket));
        when(booking.getFoodItems()).thenReturn(List.of());
        when(booking.getFoodCombos()).thenReturn(List.of());
        when(booking.getPromotion()).thenReturn(null);
        when(booking.getCoupon()).thenReturn(null);
        when(bookingRepository.findAllByBookingDateBetweenAndStatus(any(), any(), any())).thenReturn(List.of(booking));
        var resp = service.generateRevenueReport(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    @Test
    void testGenerateRevenueReportDateRange_Empty() {
        com.group5.movietheater.dto.request.DashboardRequest req = new com.group5.movietheater.dto.request.DashboardRequest();
        req.setStartDate(java.time.LocalDate.of(2024,1,1));
        req.setEndDate(java.time.LocalDate.of(2024,1,31));
        when(bookingRepository.findAllByBookingDateBetweenAndStatus(any(), any(), any())).thenReturn(List.of());
        var resp = service.generateRevenueReportDateRange(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    @Test
    void testGenerateRevenueReportDateRange_Full() {
        com.group5.movietheater.dto.request.DashboardRequest req = new com.group5.movietheater.dto.request.DashboardRequest();
        req.setStartDate(java.time.LocalDate.of(2024,1,1));
        req.setEndDate(java.time.LocalDate.of(2024,1,31));
        Booking booking = mock(Booking.class);
        Ticket ticket = mock(Ticket.class);
        when(ticket.getPrice()).thenReturn(new BigDecimal("100"));
        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        Showtime showtime = mock(Showtime.class);
        Movie movie = mock(Movie.class);
        when(movie.getVersion()).thenReturn(com.group5.movietheater.enums.MovieVersion._2D);
        when(showtime.getMovie()).thenReturn(movie);
        when(showtimeDetail.getShowtime()).thenReturn(showtime);
        when(ticket.getShowtimeDetail()).thenReturn(showtimeDetail);
        when(booking.getTickets()).thenReturn(List.of(ticket));
        when(booking.getFoodItems()).thenReturn(List.of());
        when(booking.getFoodCombos()).thenReturn(List.of());
        when(booking.getPromotion()).thenReturn(null);
        when(booking.getCoupon()).thenReturn(null);
        when(bookingRepository.findAllByBookingDateBetweenAndStatus(any(), any(), any())).thenReturn(List.of(booking));
        var resp = service.generateRevenueReportDateRange(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    @Test
    void testGetPromotionUsageStats_Empty() {
        when(promotionRepository.findAll()).thenReturn(List.of());
        when(bookingRepository.findByStatusInAndPromotionIsNotNullAndBookingDateBetween(any(), any(), any())).thenReturn(List.of());
        var resp = service.getPromotionUsageStats(java.time.LocalDateTime.now(), java.time.LocalDateTime.now());
        assertNotNull(resp);
        assertTrue(resp.isEmpty());
    }

    @Test
    void testGetPromotionUsageStats_MultiBooking_VIP_Discount() {
        // Tạo instance thật của Promotion
        com.group5.movietheater.entity.Promotion promo = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(1L)
                .title("Promo1")
                .discountValue(new BigDecimal("10"))
                .build();
        when(promotionRepository.findAll()).thenReturn(List.of(promo));

        // Booking 1: 1 ticket NORMAL
        Booking booking1 = mock(Booking.class);
        when(booking1.getPromotion()).thenReturn(promo);
        when(booking1.getBookingId()).thenReturn("1");
        Ticket ticket1 = mock(Ticket.class);
        Seat seat1 = mock(Seat.class);
        when(seat1.getType()).thenReturn(SeatType.NORMAL);
        when(ticket1.getSeat()).thenReturn(seat1);
        ShowtimeDetail showtimeDetail1 = mock(ShowtimeDetail.class);
        when(showtimeDetail1.getBasePrice()).thenReturn(new BigDecimal("100"));
        when(ticket1.getShowtimeDetail()).thenReturn(showtimeDetail1);
        when(booking1.getTickets()).thenReturn(List.of(ticket1));

        // Booking 2: 2 ticket VIP
        Booking booking2 = mock(Booking.class);
        when(booking2.getPromotion()).thenReturn(promo);
        when(booking2.getBookingId()).thenReturn("2");
        Ticket ticket2a = mock(Ticket.class);
        Seat seat2a = mock(Seat.class);
        when(seat2a.getType()).thenReturn(SeatType.VIP);
        when(ticket2a.getSeat()).thenReturn(seat2a);
        ShowtimeDetail showtimeDetail2a = mock(ShowtimeDetail.class);
        when(showtimeDetail2a.getBasePrice()).thenReturn(new BigDecimal("200"));
        when(ticket2a.getShowtimeDetail()).thenReturn(showtimeDetail2a);
        Ticket ticket2b = mock(Ticket.class);
        Seat seat2b = mock(Seat.class);
        when(seat2b.getType()).thenReturn(SeatType.VIP);
        when(ticket2b.getSeat()).thenReturn(seat2b);
        ShowtimeDetail showtimeDetail2b = mock(ShowtimeDetail.class);
        when(showtimeDetail2b.getBasePrice()).thenReturn(new BigDecimal("300"));
        when(ticket2b.getShowtimeDetail()).thenReturn(showtimeDetail2b);
        when(booking2.getTickets()).thenReturn(List.of(ticket2a, ticket2b));

        when(bookingRepository.findByStatusInAndPromotionIsNotNullAndBookingDateBetween(any(), any(), any()))
            .thenReturn(List.of(booking1, booking2));

        var resp = service.getPromotionUsageStats(java.time.LocalDateTime.now(), java.time.LocalDateTime.now());
        assertNotNull(resp);
        assertFalse(resp.isEmpty());
        assertEquals(1, resp.size());
        assertEquals("Promo1", resp.get(0).getPromotionName());
        assertEquals(2, resp.get(0).getTimesUsed());
    }

    @Test
    void testGetPromotionUsageStats_Discount0And100() {
        // Tạo instance thật của Promotion
        com.group5.movietheater.entity.Promotion promo = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(2L)
                .title("Promo2")
                .discountValue(BigDecimal.ZERO)
                .build();
        when(promotionRepository.findAll()).thenReturn(List.of(promo));
        Booking booking = mock(Booking.class);
        when(booking.getPromotion()).thenReturn(promo);
        when(booking.getBookingId()).thenReturn("3");
        Ticket ticket = mock(Ticket.class);
        Seat seat = mock(Seat.class);
        when(seat.getType()).thenReturn(SeatType.NORMAL);
        when(ticket.getSeat()).thenReturn(seat);
        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        when(showtimeDetail.getBasePrice()).thenReturn(new BigDecimal("100"));
        when(ticket.getShowtimeDetail()).thenReturn(showtimeDetail);
        when(booking.getTickets()).thenReturn(List.of(ticket));
        when(bookingRepository.findByStatusInAndPromotionIsNotNullAndBookingDateBetween(any(), any(), any()))
            .thenReturn(List.of(booking));
        var resp = service.getPromotionUsageStats(java.time.LocalDateTime.now(), java.time.LocalDateTime.now());
        assertNotNull(resp);
        assertEquals(1, resp.size());
        // Discount 100%
        promo.setDiscountValue(new BigDecimal("100"));
        resp = service.getPromotionUsageStats(java.time.LocalDateTime.now(), java.time.LocalDateTime.now());
        assertNotNull(resp);
        assertEquals(1, resp.size());
    }

    @Test
    void testCalculateTotalCouponDiscount() throws Exception {
        Booking booking = mock(Booking.class);
        Coupon coupon = mock(Coupon.class);
        when(coupon.getDiscountValue()).thenReturn(new BigDecimal("10"));
        when(booking.getCoupon()).thenReturn(coupon);
        Ticket ticket = mock(Ticket.class);
        when(ticket.getPrice()).thenReturn(new BigDecimal("100"));
        when(booking.getTickets()).thenReturn(List.of(ticket));
        List<Booking> bookings = List.of(booking);
        BigDecimal result = invokeCalculateTotalCouponDiscount(bookings);
        assertEquals(new BigDecimal("10.00"), result);
    }

    @Test
    void testCalculateTotalPromotionDiscount_PercentageAndFixed() throws Exception {
        Booking booking = mock(Booking.class);
        Promotion promo = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(1L)
                .title("Promo1")
                .discountType(DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .build();
        when(booking.getPromotion()).thenReturn(promo);
        Ticket ticket = mock(Ticket.class);
        when(ticket.getPrice()).thenReturn(new BigDecimal("100"));
        when(booking.getTickets()).thenReturn(List.of(ticket));
        List<Booking> bookings = List.of(booking);
        BigDecimal result = invokeCalculateTotalPromotionDiscount(bookings);
        assertEquals(0, result.compareTo(new BigDecimal("10.00")));
        // Fixed
        Promotion promo2 = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(2L)
                .title("Promo2")
                .discountType(DiscountType.FIXED)
                .discountValue(new BigDecimal("20"))
                .build();
        when(booking.getPromotion()).thenReturn(promo2);
        result = invokeCalculateTotalPromotionDiscount(bookings);
        assertEquals(0, result.compareTo(new BigDecimal("20.00")));
    }

    @Test
    void testGenerateRevenueReport_FoodComboAndLoyalty() {
        RevenueRequest req = new RevenueRequest();
        req.setMonth(1);
        req.setYear(2024);
        // Booking có food combo, loyalty, promotion, coupon
        Booking booking = mock(Booking.class);
        // Ticket
        Ticket ticket = mock(Ticket.class);
        when(ticket.getPrice()).thenReturn(new BigDecimal("100"));
        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        Showtime showtime = mock(Showtime.class);
        Movie movie = mock(Movie.class);
        when(movie.getVersion()).thenReturn(com.group5.movietheater.enums.MovieVersion._2D);
        when(showtime.getMovie()).thenReturn(movie);
        when(showtimeDetail.getShowtime()).thenReturn(showtime);
        when(ticket.getShowtimeDetail()).thenReturn(showtimeDetail);
        when(booking.getTickets()).thenReturn(List.of(ticket));
        // Food combo
        BookingFoodCombo combo = mock(BookingFoodCombo.class);
        FoodCombo foodCombo = mock(FoodCombo.class);
        FoodComboItem comboItem1 = mock(FoodComboItem.class);
        FoodItem comboFood1 = mock(FoodItem.class);
        when(comboFood1.getName()).thenReturn("ComboFood1");
        when(comboFood1.getPrice()).thenReturn(new BigDecimal("20"));
        when(comboItem1.getQuantity()).thenReturn(2);
        when(comboItem1.getFoodItem()).thenReturn(comboFood1);
        FoodComboItem comboItem2 = mock(FoodComboItem.class);
        FoodItem comboFood2 = mock(FoodItem.class);
        when(comboFood2.getName()).thenReturn("ComboFood2");
        when(comboFood2.getPrice()).thenReturn(new BigDecimal("25"));
        when(comboItem2.getQuantity()).thenReturn(3);
        when(comboItem2.getFoodItem()).thenReturn(comboFood2);
        when(foodCombo.getItems()).thenReturn(List.of(comboItem1, comboItem2));
        when(foodCombo.getPrice()).thenReturn(new BigDecimal("50"));
        when(combo.getCombo()).thenReturn(foodCombo);
        when(combo.getQuantity()).thenReturn(2);
        when(booking.getFoodCombos()).thenReturn(List.of(combo));
        // Food combo empty
        BookingFoodCombo comboEmpty = mock(BookingFoodCombo.class);
        FoodCombo foodComboEmpty = mock(FoodCombo.class);
        when(foodComboEmpty.getItems()).thenReturn(List.of());
        when(foodComboEmpty.getPrice()).thenReturn(BigDecimal.ZERO);
        when(comboEmpty.getCombo()).thenReturn(foodComboEmpty);
        when(comboEmpty.getQuantity()).thenReturn(1);
        // Add both combos
        when(booking.getFoodCombos()).thenReturn(List.of(combo, comboEmpty));
        // Food item
        BookingFoodItem foodItem = mock(BookingFoodItem.class);
        FoodItem food = mock(FoodItem.class);
        when(food.getName()).thenReturn("Popcorn");
        when(food.getPrice()).thenReturn(new BigDecimal("30"));
        when(foodItem.getFoodItem()).thenReturn(food);
        when(foodItem.getQuantity()).thenReturn(3);
        when(booking.getFoodItems()).thenReturn(List.of(foodItem));
        // Promotion
        Promotion promo = com.group5.movietheater.entity.Promotion.builder()
                .promotionId(1L)
                .title("Promo1")
                .discountType(com.group5.movietheater.enums.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .build();
        when(booking.getPromotion()).thenReturn(promo);
        // Coupon
        Coupon coupon = mock(Coupon.class);
        when(coupon.getDiscountValue()).thenReturn(new BigDecimal("5"));
        when(booking.getCoupon()).thenReturn(coupon);
        // Loyalty
        User user = mock(User.class);
        CustomerLoyalty loyalty = mock(CustomerLoyalty.class);
        LoyaltyTier tier = mock(LoyaltyTier.class);
        when(tier.getDiscountPercentage()).thenReturn(10.0);
        when(loyalty.getCurrentTier()).thenReturn(tier);
        when(user.getCustomerLoyalty()).thenReturn(loyalty);
        when(booking.getUser()).thenReturn(user);
        when(bookingRepository.findAllByBookingDateBetweenAndStatus(any(), any(), any())).thenReturn(List.of(booking));
        var resp = service.generateRevenueReport(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    @Test
    void testGenerateRevenueReportDateRange_FoodComboEdgeCases() {
        com.group5.movietheater.dto.request.DashboardRequest req = new com.group5.movietheater.dto.request.DashboardRequest();
        req.setStartDate(java.time.LocalDate.of(2024,1,1));
        req.setEndDate(java.time.LocalDate.of(2024,1,31));
        // Booking có combo quantity lớn, combo item quantity lớn, loyalty tier null
        Booking booking = mock(Booking.class);
        // Ticket
        Ticket ticket = mock(Ticket.class);
        when(ticket.getPrice()).thenReturn(new BigDecimal("100"));
        ShowtimeDetail showtimeDetail = mock(ShowtimeDetail.class);
        Showtime showtime = mock(Showtime.class);
        Movie movie = mock(Movie.class);
        when(movie.getVersion()).thenReturn(com.group5.movietheater.enums.MovieVersion._2D);
        when(showtime.getMovie()).thenReturn(movie);
        when(showtimeDetail.getShowtime()).thenReturn(showtime);
        when(ticket.getShowtimeDetail()).thenReturn(showtimeDetail);
        when(booking.getTickets()).thenReturn(List.of(ticket));
        // Food combo
        BookingFoodCombo combo = mock(BookingFoodCombo.class);
        FoodCombo foodCombo = mock(FoodCombo.class);
        FoodComboItem comboItem1 = mock(FoodComboItem.class);
        FoodItem comboFood1 = mock(FoodItem.class);
        when(comboFood1.getName()).thenReturn("ComboFood1");
        when(comboFood1.getPrice()).thenReturn(new BigDecimal("20"));
        when(comboItem1.getQuantity()).thenReturn(5);
        when(comboItem1.getFoodItem()).thenReturn(comboFood1);
        when(foodCombo.getItems()).thenReturn(List.of(comboItem1));
        when(foodCombo.getPrice()).thenReturn(new BigDecimal("200"));
        when(combo.getCombo()).thenReturn(foodCombo);
        when(combo.getQuantity()).thenReturn(3);
        when(booking.getFoodCombos()).thenReturn(List.of(combo));
        // Loyalty tier null
        User user = mock(User.class);
        CustomerLoyalty loyalty = mock(CustomerLoyalty.class);
        when(loyalty.getCurrentTier()).thenReturn(null);
        when(user.getCustomerLoyalty()).thenReturn(loyalty);
        when(booking.getUser()).thenReturn(user);
        when(bookingRepository.findAllByBookingDateBetweenAndStatus(any(), any(), any())).thenReturn(List.of(booking));
        var resp = service.generateRevenueReportDateRange(req);
        assertEquals(200, resp.getStatusCode());
        assertNotNull(resp.getData());
    }

    // --- Reflection helpers for private methods ---
    private void invokeValidateRequest(RevenueRequest req) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("validateRequest", RevenueRequest.class);
        m.setAccessible(true);
        m.invoke(service, req);
    }
    private LocalDate[] invokeGetMonthRange(RevenueRequest req) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("getMonthRange", RevenueRequest.class);
        m.setAccessible(true);
        return (LocalDate[]) m.invoke(service, req);
    }
    private BigDecimal invokeCalculateSeatPrice(Seat seat, BigDecimal base) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("calculateSeatPrice", Seat.class, BigDecimal.class);
        m.setAccessible(true);
        return (BigDecimal) m.invoke(service, seat, base);
    }
    private BigDecimal invokeApplyDiscountsToPrice(BigDecimal price, Booking booking) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("applyDiscountsToPrice", BigDecimal.class, Booking.class);
        m.setAccessible(true);
        return (BigDecimal) m.invoke(service, price, booking);
    }
    private BigDecimal invokeApplyLoyaltyDiscount(BigDecimal price, Booking booking) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("applyLoyaltyDiscount", BigDecimal.class, Booking.class);
        m.setAccessible(true);
        return (BigDecimal) m.invoke(service, price, booking);
    }
    private void invokeUpdateOrAddReportDetail(List<Map<String, Object>> details, String productName, int quantity, BigDecimal unitPrice, BigDecimal totalRevenue) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("updateOrAddReportDetail", List.class, String.class, int.class, BigDecimal.class, BigDecimal.class);
        m.setAccessible(true);
        m.invoke(service, details, productName, quantity, unitPrice, totalRevenue);
    }

    // --- Reflection helpers for private methods bổ sung ---
    private BigDecimal invokeCalculateTotalCouponDiscount(List<Booking> bookings) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("calculateTotalCouponDiscount", List.class);
        m.setAccessible(true);
        return (BigDecimal) m.invoke(service, bookings);
    }
    private BigDecimal invokeCalculateTotalPromotionDiscount(List<Booking> bookings) throws Exception {
        var m = DashboardServiceImpl.class.getDeclaredMethod("calculateTotalPromotionDiscount", List.class);
        m.setAccessible(true);
        return (BigDecimal) m.invoke(service, bookings);
    }
}
