package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.BookingFoodCombo;
import com.group5.movietheater.entity.BookingFoodItem;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodCombo;
import com.group5.movietheater.entity.ShowTimeDetailSeat;
import com.group5.movietheater.entity.FoodComboItem;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.Coupon;
import com.group5.movietheater.entity.PointHistory;
import com.group5.movietheater.entity.Transaction;
import com.group5.movietheater.dto.request.VietQrCallbackRequest;
import com.group5.movietheater.service.BookingService;
import com.group5.movietheater.service.LoyaltyPointService;
import com.group5.movietheater.service.VietQrService;
import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.response.ResponseObject;

import com.group5.movietheater.enums.BookingChannel;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.CustomerLoyaltyRepository;
import com.group5.movietheater.repository.PointHistoryRepository;
import com.group5.movietheater.repository.TransactionRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.repository.CouponRepository;
import com.group5.movietheater.repository.ShowTimeDetailSeatRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;
import com.group5.movietheater.repository.FoodItemRepository;
import com.group5.movietheater.repository.FoodComboRepository;
import com.group5.movietheater.repository.TicketRepository;
import com.group5.movietheater.service.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private static final int PAYMENT_EXPIRY_MINUTES = 5;

    private final BookingRepository bookingRepository;
    private final TransactionRepository transactionRepository;
    private final ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
    private final FoodItemRepository foodItemRepository;
    private final FoodComboRepository foodComboRepository;
    private final CouponRepository couponRepository;
    private final LoyaltyPointService loyaltyPointService;
    private final UserRepository userRepository;
    private final CustomerLoyaltyRepository customerLoyaltyRepository;
    private final TicketRepository ticketRepository;
    private final BookingService bookingService;
    private final PointHistoryRepository pointHistoryRepository;
    private final ShowtimeDetailRepository showtimeDetailRepository;
    private final VietQrService vietQrService;

    // ========== VietQR Payment ==========

    @Override
    @Transactional
    public ResponseObject createVietQrPayment(String email) {
        Booking booking = getValidBookingForPayment(email);

        try {
            Map<String, Object> qrData = vietQrService.generateQrCode(booking);

            return new ResponseObject(
                    HttpStatus.OK.value(),
                    "VietQR payment created successfully. Payment must be completed within "
                            + PAYMENT_EXPIRY_MINUTES + " minutes.",
                    Map.of(
                            "qrData", qrData,
                            "bookingId", booking.getBookingId(),
                            "totalPrice", booking.getTotalPrice(),
                            "expiryTime", booking.getPaymentExpiryTime(),
                            "remainingMinutes",
                            Duration.between(LocalDateTime.now(), booking.getPaymentExpiryTime())
                                    .toMinutes()));
        } catch (Exception e) {
            throw new RuntimeException("Error creating VietQR payment", e);
        }
    }

    @Override
    @Transactional
    public ResponseObject handleVietQrCallback(VietQrCallbackRequest callbackRequest) {
        log.info("VietQR callback received: orderId={}, amount={}, transType={}, content={}",
                callbackRequest.getOrderId(), callbackRequest.getAmount(),
                callbackRequest.getTransType(), callbackRequest.getContent());

        // Only process credit transactions (money received)
        if (!"C".equals(callbackRequest.getTransType())) {
            log.warn("Ignoring non-credit transaction: {}", callbackRequest.getTransType());
            return new ResponseObject(HttpStatus.OK.value(), "Ignored non-credit transaction", null);
        }

        // Find booking by orderId or by parsing content
        String orderId = callbackRequest.getOrderId();
        String content = callbackRequest.getContent();

        // If orderId is missing, try to extract from content (VietQR prepends its own code like "VQRxxx MV <orderId>")
        if ((orderId == null || orderId.isEmpty()) && content != null && content.contains("MV ")) {
            int mvIndex = content.indexOf("MV ");
            orderId = content.substring(mvIndex + 3).trim();
            log.info("Extracted orderId from content: {}", orderId);
        }

        if (orderId == null || orderId.isEmpty()) {
            log.warn("VietQR callback missing orderId and could not extract from content: {}", content);
            return new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Missing orderId", null);
        }

        // Search for booking — orderId could be full bookingId or suffix
        Optional<Booking> bookingOpt = bookingRepository.findById(orderId);
        if (bookingOpt.isEmpty()) {
            // Try matching by suffix (last 13 chars of bookingId)
            bookingOpt = bookingRepository.findByBookingIdEndingWith(orderId);
        }

        // Last resort: try extracting orderId from content if orderId-based search failed
        if (bookingOpt.isEmpty() && content != null && content.contains("MV ")) {
            int mvIndex = content.indexOf("MV ");
            String contentOrderId = content.substring(mvIndex + 3).trim();
            if (!contentOrderId.equals(orderId)) {
                log.info("Retrying with orderId from content: {}", contentOrderId);
                bookingOpt = bookingRepository.findById(contentOrderId);
                if (bookingOpt.isEmpty()) {
                    bookingOpt = bookingRepository.findByBookingIdEndingWith(contentOrderId);
                }
            }
        }

        if (bookingOpt.isEmpty()) {
            log.warn("No booking found for orderId: {}, content: {}", orderId, content);
            return new ResponseObject(HttpStatus.NOT_FOUND.value(), "Booking not found", null);
        }

        Booking booking = bookingOpt.get();

        // Validate booking is waiting for payment
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            log.warn("Booking {} not in CONFIRMED state, current: {}", booking.getBookingId(), booking.getStatus());
            return new ResponseObject(HttpStatus.OK.value(), "Booking already processed", null);
        }

        // Validate amount matches
        long expectedAmount = booking.getTotalPrice().longValue();
        long receivedAmount = callbackRequest.getAmount();
        if (receivedAmount < expectedAmount) {
            log.warn("Amount mismatch for booking {}: expected={}, received={}",
                    booking.getBookingId(), expectedAmount, receivedAmount);
            return new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Insufficient payment amount", null);
        }

        // Process successful payment
        processSuccessfulPayment(booking, "VIETQR");

        log.info("VietQR payment processed successfully for booking: {}", booking.getBookingId());
        return new ResponseObject(HttpStatus.OK.value(), "Payment processed successfully",
                Map.of("bookingId", booking.getBookingId()));
    }

    @Override
    public ResponseObject getPaymentStatus(String email) {
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Optional<Booking> bookingOpt = bookingRepository
                .findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                        BookingStatus.CONFIRMED, currentUser, currentUser.getUserId(), currentUser.getUserId());

        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            // Still CONFIRMED = still waiting for payment
            if (LocalDateTime.now().isAfter(booking.getPaymentExpiryTime())) {
                handleExpiredBooking(booking);
                return new ResponseObject(HttpStatus.OK.value(), "Payment expired",
                        Map.of("status", "EXPIRED", "bookingId", booking.getBookingId()));
            }
            return new ResponseObject(HttpStatus.OK.value(), "Waiting for payment",
                    Map.of("status", "WAITING",
                            "bookingId", booking.getBookingId(),
                            "remainingSeconds",
                            Duration.between(LocalDateTime.now(), booking.getPaymentExpiryTime()).toSeconds()));
        }

        // Check if there's a recently paid booking
        Optional<Booking> paidBookingOpt = bookingRepository
                .findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                        BookingStatus.PAID, currentUser, currentUser.getUserId(), currentUser.getUserId());

        if (paidBookingOpt.isPresent()) {
            return new ResponseObject(HttpStatus.OK.value(), "Payment completed",
                    Map.of("status", "PAID", "bookingId", paidBookingOpt.get().getBookingId()));
        }

        return new ResponseObject(HttpStatus.OK.value(), "No pending payment",
                Map.of("status", "NONE"));
    }

    // ========== Cash Payment ==========

    @Override
    @Transactional
    public ResponseObject processCashPayment(String email, BigDecimal cashAmount) {
        Booking booking = getValidBookingForPayment(email);

        if (cashAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return new ResponseObject(
                    HttpStatus.BAD_REQUEST.value(),
                    "Invalid cash amount",
                    Map.of("message", "Cash amount must be greater than 0"));
        }

        BigDecimal totalPrice = booking.getTotalPrice();
        if (cashAmount.compareTo(totalPrice) < 0) {
            return new ResponseObject(
                    HttpStatus.BAD_REQUEST.value(),
                    "Insufficient cash amount",
                    Map.of(
                            "totalPrice", totalPrice,
                            "requiredAmount", totalPrice.subtract(cashAmount),
                            "message",
                            "You need additional " + totalPrice.subtract(cashAmount) + " to complete this payment"));
        }

        processSuccessfulPayment(booking, "CASH");

        return new ResponseObject(
                HttpStatus.OK.value(),
                "Cash payment processed successfully",
                Map.of(
                        "totalPrice", totalPrice,
                        "cashReceived", cashAmount,
                        "change", cashAmount.subtract(totalPrice),
                        "bookingId", booking.getBookingId()));
    }

    // ========== Scheduled Jobs ==========

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cancelExpiredConfirmedBookings() {
        List<Booking> expiredBookings = bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(
                BookingStatus.CONFIRMED, LocalDateTime.now());

        expiredBookings.forEach(this::handleExpiredBooking);

        if (!expiredBookings.isEmpty()) {
            if (log.isInfoEnabled()) {
                log.info("Cancelled {} expired bookings", expiredBookings.size());
            }
        }
    }

    // ========== PRIVATE METHODS ==========

    private Booking getValidBookingForPayment(String email) {
        User currentUser =
                userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Booking booking = bookingRepository
                .findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                        BookingStatus.CONFIRMED, currentUser, currentUser.getUserId(), currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("No confirm booking found"));

        if (LocalDateTime.now().isAfter(booking.getPaymentExpiryTime())) {
            handleExpiredBooking(booking);
            throw new ConflictException("Payment time expired. Please book again.");
        }

        return booking;
    }

    private void processSuccessfulPayment(Booking booking, String paymentMethod) {
        // 1. Update booking status
        booking.setStatus(BookingStatus.PAID);
        bookingRepository.save(booking);

        // 2. Deduct food item quantities
        for (BookingFoodItem bfi : booking.getFoodItems()) {
            FoodItem item = bfi.getFoodItem();
            int ordered = bfi.getQuantity();

            if (item.getQuantityAvailable() < ordered) {
                throw new BadRequestException("Not enough quantity for food item: " + item.getName());
            }

            item.setQuantityAvailable(item.getQuantityAvailable() - ordered);
            foodItemRepository.save(item);
        }

        // 3. Deduct combo quantities
        for (BookingFoodCombo bfc : booking.getFoodCombos()) {
            FoodCombo combo = bfc.getCombo();
            int ordered = bfc.getQuantity();

            if (combo.isLimitedQuantity()) {
                if (combo.getQuantityAvailable() == null || combo.getQuantityAvailable() < ordered) {
                    throw new BadRequestException("Not enough quantity for combo: " + combo.getName());
                }
                combo.setQuantityAvailable(combo.getQuantityAvailable() - ordered);
                foodComboRepository.save(combo);

                for (FoodComboItem comboItem : combo.getItems()) {
                    FoodItem item = comboItem.getFoodItem();
                    int required = comboItem.getQuantity() * ordered;

                    if (item.getQuantityAvailable() < required) {
                        throw new BadRequestException(
                                "Not enough quantity for item: " + item.getName() + " in combo: " + combo.getName());
                    }

                    item.setQuantityAvailable(item.getQuantityAvailable() - required);
                    foodItemRepository.save(item);
                }
            } else {
                for (FoodComboItem comboItem : combo.getItems()) {
                    FoodItem item = comboItem.getFoodItem();
                    int required = comboItem.getQuantity() * ordered;

                    if (item.getQuantityAvailable() < required) {
                        throw new BadRequestException("Not enough quantity for item: " + item.getName());
                    }

                    item.setQuantityAvailable(item.getQuantityAvailable() - required);
                    foodItemRepository.save(item);
                }
            }
        }

        // 4. Update seat statuses
        if (booking.getTickets() != null && !booking.getTickets().isEmpty()) {
            updateSeatStatuses(booking, SeatStatus.BOOKED);
        }

        // 5. Update coupon usage
        if (booking.getCoupon() != null) {
            Coupon coupon = booking.getCoupon();
            coupon.incrementUsage();
            couponRepository.save(coupon);
        }

        // 6. Handle successful payment for online bookings
        if (booking.getChannel() == BookingChannel.ONLINE) {
            try {
                bookingService.handleSuccessfulPayment(booking.getBookingId());
            } catch (Exception e) {
                if (log.isErrorEnabled()) {
                    log.error("Failed to handle successful payment for booking {}", booking.getBookingId(), e);
                }
            }
        }

        // 7. Create transaction record
        createTransaction(booking, "SUCCESS", paymentMethod);

        try {
            loyaltyPointService.awardPointsForBooking(booking);
        } catch (Exception e) {
            log.error("Error awarding loyalty points", e);
        }
    }

    private void handleExpiredBooking(Booking booking) {
        booking.setStatus(BookingStatus.EXPIRED);
        bookingRepository.save(booking);

        updateSeatStatuses(booking, SeatStatus.AVAILABLE);
        createTransaction(booking, "FAILED", "SYSTEM");

        // Refund points if used
        if (booking.getPointsUsed() != null && booking.getPointsUsed() > 0) {
            CustomerLoyalty loyalty = customerLoyaltyRepository
                    .findByUser(booking.getUser())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin tích điểm"));

            loyalty.setCurrentPoints(loyalty.getCurrentPoints() + booking.getPointsUsed());
            customerLoyaltyRepository.save(loyalty);

            PointHistory pointHistory = new PointHistory();
            pointHistory.setType("REFUND_BOOKING");
            pointHistory.setAmount(booking.getPointsUsed());
            pointHistory.setBooking(booking);
            pointHistory.setDateTime(LocalDateTime.now());
            pointHistory.setUser(booking.getUser());
            pointHistoryRepository.save(pointHistory);
        }
    }

    private void updateSeatStatuses(Booking booking, SeatStatus status) {
        booking.getTickets().forEach(ticket -> {
            ShowTimeDetailSeat detailSeat = showTimeDetailSeatRepository
                    .findByShowtimeDetailAndSeatId(
                            ticket.getShowtimeDetail(), ticket.getSeat().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
            detailSeat.setSeatStatus(status);
            showTimeDetailSeatRepository.save(detailSeat);
        });
    }

    private void createTransaction(Booking booking, String status, String type) {
        Long movieId = null;
        String movieName = null;

        if (booking.getTickets() != null && !booking.getTickets().isEmpty()) {
            movieId = booking.getTickets()
                    .get(0)
                    .getShowtimeDetail()
                    .getShowtime()
                    .getMovie()
                    .getMovieId();
            movieName = booking.getTickets()
                    .get(0)
                    .getShowtimeDetail()
                    .getShowtime()
                    .getMovie()
                    .getTitle();
        }

        Transaction transaction = Transaction.builder()
                .booking(booking)
                .transactionDate(LocalDateTime.now())
                .status(status)
                .type(type)
                .amount(booking.getTotalPrice())
                .movieId(movieId)
                .movieName(movieName)
                .userId(booking.getUser().getUserId())
                .build();

        transactionRepository.save(transaction);
    }
}