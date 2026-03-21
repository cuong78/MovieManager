package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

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
import com.group5.movietheater.service.BookingService;
import com.group5.movietheater.service.LoyaltyPointService;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

    // Fix: Extract constants for literals and response codes
    private static final int PAYMENT_EXPIRY_MINUTES = 5;
    private static final String VNPAY_SUCCESS_CODE = "00";
    private static final String RSP_CODE_KEY = "RspCode";
    private static final String MESSAGE_KEY = "Message";
    private static final String PAYMENT_CANCELED_CODE = "24";
    private static final String TRANSACTION_FAILED_CODE = "02";
    private static final String PAYMENT_PENDING_CODE = "91";

    // Character constants for StringBuilder operations
    private static final char EQUALS_CHAR = '=';
    private static final char AMPERSAND_CHAR = '&';
    private static final char QUESTION_MARK_CHAR = '?';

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
    @Value("${payment.vnpay.ip-address}")
    private String vnpayIpAddress;
    @Value("${frontend.url.payment.return}")
    private String vnpayReturnUrl;

    @Override
    @Transactional
    public ResponseObject createVnPayUrl(String email) {
        Booking booking = getValidBookingForPayment(email);

        try {
            String vnpUrl = createVNPayPaymentUrl(booking);
            return new ResponseObject(
                    HttpStatus.OK.value(),
                    "VNPay URL created successfully. Payment must be completed within " + PAYMENT_EXPIRY_MINUTES
                            + " minutes.",
                    Map.of(
                            "vnpayUrl", vnpUrl,
                            "expiryTime", booking.getPaymentExpiryTime(),
                            "remainingMinutes",
                            Duration.between(LocalDateTime.now(), booking.getPaymentExpiryTime())
                                    .toMinutes()));
        } catch (Exception e) {
            throw new RuntimeException("Error creating VNPay URL", e);
        }
    }

    @Override
    @Transactional
    public ResponseObject processCashPayment(String email, BigDecimal cashAmount) {
        Booking booking = getValidBookingForPayment(email);

        // Validate cash amount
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
                            "totalPrice",
                            totalPrice,
                            "requiredAmount",
                            totalPrice.subtract(cashAmount),
                            "message",
                            "You need additional " + totalPrice.subtract(cashAmount) + " to complete this payment"));
        }

        // Process payment
        processSuccessfulPayment(booking, "CASH");

        return new ResponseObject(
                HttpStatus.OK.value(),
                "Cash payment processed successfully",
                Map.of(
                        "totalPrice",
                        totalPrice,
                        "cashReceived",
                        cashAmount,
                        "change",
                        cashAmount.subtract(totalPrice),
                        "bookingId",
                        booking.getBookingId()));
    }

    @Override
    public Map<String, String> handleVNPayReturn(Map<String, String> params) {
        Map<String, String> response = new HashMap<>();

        try {
            String vnp_ResponseCode = params.get("vnp_ResponseCode");
            String vnp_TxnRef = params.get("vnp_TxnRef");

            Booking booking = bookingRepository
                    .findById(vnp_TxnRef)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

            // Validate booking status
            if (booking.getStatus() != BookingStatus.CONFIRMED) {
                return createErrorResponse("97", "Booking is not in a valid state for payment");
            }

            // Check payment expiry
            if (LocalDateTime.now().isAfter(booking.getPaymentExpiryTime())) {
                handleExpiredBooking(booking);
                return createErrorResponse("98", "Payment time expired");
            }

            // Process payment result
            // Fix: Replace literal "00" with constant
            if (VNPAY_SUCCESS_CODE.equals(vnp_ResponseCode)) {
                processSuccessfulPayment(booking, "VNPay");
                response.put(RSP_CODE_KEY, VNPAY_SUCCESS_CODE);
                response.put(MESSAGE_KEY, "Payment successful");
            } else {
                handleFailedPayment(booking, "VNPay");
                response.put(RSP_CODE_KEY, "99");
                response.put(MESSAGE_KEY, getVnPayErrorMessage(vnp_ResponseCode));
            }

        } catch (Exception e) {
            response.put(RSP_CODE_KEY, "99");
            response.put(MESSAGE_KEY, "Error processing payment: " + e.getMessage());
        }

        return response;
    }

    @Override
    public Map<String, String> handleVNPayIPN(Map<String, String> params) {
        return handleVNPayReturn(params);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cancelExpiredConfirmedBookings() {
        List<Booking> expiredBookings = bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(
                BookingStatus.CONFIRMED, LocalDateTime.now());

        expiredBookings.forEach(this::handleExpiredBooking);

        if (!expiredBookings.isEmpty()) {
            // Fix: Replace System.out.println with proper logging
            if (log.isInfoEnabled()) {
                log.info("Cancelled {} expired bookings", expiredBookings.size());
            }
        }
    }

    // ========== PRIVATE METHODS ==========

    private Booking getValidBookingForPayment(String email) {
        User currentUser =
                userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Tìm booking CONFIRMED được tạo bởi user hiện tại HOẶC thuộc về user hiện tại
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

    private String createVNPayPaymentUrl(Booking booking) throws Exception {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String formattedExpireDate = booking.getPaymentExpiryTime().format(formatter);

        Map<String, String> vnpParams = new TreeMap<>();
        vnpParams.put("vnp_Version", "2.1.0");
        vnpParams.put("vnp_Command", "pay");
        vnpParams.put("vnp_TmnCode", "EPPZ8GHG");
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_CurrCode", "VND");
        vnpParams.put("vnp_TxnRef", booking.getBookingId());
        vnpParams.put("vnp_OrderInfo", "Payment for booking: " + booking.getBookingId());
        vnpParams.put("vnp_OrderType", "other");
        vnpParams.put(
                "vnp_Amount",
                // Fix: Remove empty string concatenation
                String.valueOf(booking.getTotalPrice().multiply(BigDecimal.valueOf(100)).intValue()));
        vnpParams.put("vnp_ReturnUrl", vnpayReturnUrl);
        vnpParams.put("vnp_CreateDate", LocalDateTime.now().format(formatter));
        vnpParams.put("vnp_IpAddr", vnpayIpAddress);
        vnpParams.put("vnp_ExpireDate", formattedExpireDate);

        String signData = buildSignData(vnpParams);
        vnpParams.put("vnp_SecureHash", generateHMAC("WSKTLB2LNQZR8CZVK6YGGQ8NPZ9GIXC1", signData));

        return buildPaymentUrl("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html", vnpParams);
    }

    private String buildSignData(Map<String, String> params) throws Exception {
        StringBuilder signData = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            signData.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
//signData.append(entry.getKey())
                    // Fix: Use char instead of string for append operations
                    .append(EQUALS_CHAR)
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
//.append(entry.getValue()) 
                    .append(AMPERSAND_CHAR);
        }
        return signData.deleteCharAt(signData.length() - 1).toString();
    }

    private String buildPaymentUrl(String baseUrl, Map<String, String> params) throws Exception {
        StringBuilder urlBuilder = new StringBuilder(baseUrl).append(QUESTION_MARK_CHAR);
        for (Map.Entry<String, String> entry : params.entrySet()) {
            urlBuilder
                    .append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    // Fix: Use char instead of string for append operations
                    .append(EQUALS_CHAR)
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                    .append(AMPERSAND_CHAR);
        }
        return urlBuilder.deleteCharAt(urlBuilder.length() - 1).toString();
    }

    private String generateHMAC(String secretKey, String signData) throws Exception {
        Mac hmacSha512 = Mac.getInstance("HmacSHA512");
        hmacSha512.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));

        StringBuilder result = new StringBuilder();
        for (byte b : hmacSha512.doFinal(signData.getBytes(StandardCharsets.UTF_8))) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    private void processSuccessfulPayment(
            Booking booking, String paymentMethod) {
        // 1. Cập nhật trạng thái booking
        booking.setStatus(BookingStatus.PAID);
        bookingRepository.save(booking);

        // 3. Trừ số lượng món ăn lẻ
        for (BookingFoodItem bfi : booking.getFoodItems()) {
            FoodItem item = bfi.getFoodItem();
            int ordered = bfi.getQuantity();

            if (item.getQuantityAvailable() < ordered) {
                throw new BadRequestException("Not enough quantity for food item: " + item.getName());
            }

            item.setQuantityAvailable(item.getQuantityAvailable() - ordered);
            foodItemRepository.save(item);
        }

        // 4. Trừ số lượng combo và/hoặc các món bên trong
        for (BookingFoodCombo bfc : booking.getFoodCombos()) {
            FoodCombo combo = bfc.getCombo();
            int ordered = bfc.getQuantity();

            if (combo.isLimitedQuantity()) {
                // Trừ số lượng combo
                if (combo.getQuantityAvailable() == null || combo.getQuantityAvailable() < ordered) {
                    throw new BadRequestException("Not enough quantity for combo: " + combo.getName());
                }
                combo.setQuantityAvailable(combo.getQuantityAvailable() - ordered);
                foodComboRepository.save(combo);

                // Trừ luôn từng món trong combo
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
                // Combo không giới hạn → chỉ trừ từng món bên trong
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

        // 5. Cập nhật trạng thái ghế (chỉ nếu có vé)
        if (booking.getTickets() != null && !booking.getTickets().isEmpty()) {
            updateSeatStatuses(booking, SeatStatus.BOOKED);
        }

        // 6. Cập nhật coupon nếu có
        if (booking.getCoupon() != null) {
            Coupon coupon = booking.getCoupon();
            coupon.incrementUsage();
            couponRepository.save(coupon);
        }

        // After successful payment
        if (booking.getChannel() == BookingChannel.ONLINE) {
            try {
                bookingService.handleSuccessfulPayment(booking.getBookingId());
            } catch (Exception e) {
                // Fix: Guard log statement with level check
                if (log.isErrorEnabled()) {
                    log.error("Failed to handle successful payment for booking {}", booking.getBookingId(), e);
                }
            }
        }

        // 7. Tạo bản ghi giao dịch
        createTransaction(booking, "SUCCESS", paymentMethod);

        try {
            loyaltyPointService.awardPointsForBooking(booking);
        } catch (Exception e) {
            log.error("Error awarding loyalty points", e);
        }
    }

    private void handleFailedPayment(Booking booking, String paymentMethod) {
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        createTransaction(booking, "FAILED", paymentMethod);
    }

    private void handleExpiredBooking(Booking booking) {
        booking.setStatus(BookingStatus.EXPIRED);
        bookingRepository.save(booking);

        updateSeatStatuses(booking, SeatStatus.AVAILABLE);
        createTransaction(booking, "FAILED", "SYSTEM");

        // Thêm phần hoàn điểm
        if (booking.getPointsUsed() != null && booking.getPointsUsed() > 0) {
            CustomerLoyalty loyalty = customerLoyaltyRepository
                    .findByUser(booking.getUser())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin tích điểm"));

            loyalty.setCurrentPoints(loyalty.getCurrentPoints() + booking.getPointsUsed());
            customerLoyaltyRepository.save(loyalty);

            // Ghi lịch sử hoàn điểm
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

    private void createTransaction(
            Booking booking, String status, String type) {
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

    private Map<String, String> createErrorResponse(String code, String message) {
        Map<String, String> response = new HashMap<>();
        response.put(RSP_CODE_KEY, code);
        response.put(MESSAGE_KEY, message);
        return response;
    }

    private String getVnPayErrorMessage(String responseCode) {
        switch (responseCode) {
            case PAYMENT_CANCELED_CODE:
                return "Payment canceled by user";
            case TRANSACTION_FAILED_CODE:
                return "Transaction failed";
            case PAYMENT_PENDING_CODE:
                return "Payment pending";
            default:
                return "Payment failed with error code: " + responseCode;
        }
    }
}