package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import com.group5.movietheater.enums.BookingChannel;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.enums.SeatType;
import com.group5.movietheater.repository.BookingRepository;
import com.group5.movietheater.repository.PointHistoryRepository;
import com.group5.movietheater.repository.ShowtimeDetailRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.repository.PromotionRepository;
import com.group5.movietheater.repository.TicketRepository;
import com.group5.movietheater.repository.ShowTimeDetailSeatRepository;
import com.group5.movietheater.repository.TransactionRepository;
import com.group5.movietheater.repository.FoodItemRepository;
import com.group5.movietheater.repository.FoodComboRepository;
import com.group5.movietheater.repository.CouponRepository;
import com.group5.movietheater.repository.CustomerLoyaltyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.internal.BookingCustomerInfo;
import com.group5.movietheater.dto.internal.DiscountApplicationResult;
import com.group5.movietheater.dto.request.BookingRequest;
import com.group5.movietheater.dto.request.FoodComboOrder;
import com.group5.movietheater.dto.request.FoodItemOrder;
import com.group5.movietheater.dto.request.FoodOnlyBookingRequest;
import com.group5.movietheater.dto.response.BookingPreviewResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.entity.Promotion;
import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.Ticket;
import com.group5.movietheater.entity.ShowtimeDetail;
import com.group5.movietheater.entity.BookingFoodItem;
import com.group5.movietheater.entity.BookingFoodCombo;
import com.group5.movietheater.entity.ShowTimeDetailSeat;
import com.group5.movietheater.entity.LoyaltyTier;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.PointHistory;
import com.group5.movietheater.entity.Coupon;
import com.group5.movietheater.entity.CinemaRoom;
import com.group5.movietheater.entity.FoodItem;
import com.group5.movietheater.entity.FoodCombo;
import com.group5.movietheater.entity.Transaction;
import com.group5.movietheater.entity.Seat;

import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.BookingMapper;

import com.group5.movietheater.service.BookingService;
import com.group5.movietheater.service.EmailService;
import com.group5.movietheater.service.QRCodeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private static final int CONFIRM_EXPIRY_MINUTES = 2;
    private static final int PAYMENT_EXPIRY_MINUTES = 5;
    
    // Constants to avoid duplicate literals
    private static final String BOOKING_NOT_FOUND = "Booking not found";
    @SuppressWarnings("PMD.AvoidDuplicateLiterals")
    private static final String USER_NOT_FOUND = "User not found";
    private static final String SEAT_NOT_FOUND = "Seat not found";
    private static final String SEAT_NOT_FOUND_IN_SHOWTIME = "Seat not found in showtime";
    private static final String BOOKING_ID_KEY = "bookingId";
    private static final String STATUS_KEY = "status";
    private static final String TOTAL_PRICE_KEY = "totalPrice";
    private static final String NAME_KEY = "name";
    private static final String QUANTITY_KEY = "quantity";
    private static final String LOYALTY_POINTS_NOT_FOUND = "Không tìm thấy thông tin tích điểm";

    private final UserRepository userRepository;
    private final ShowtimeDetailRepository showtimeDetailRepository;
    private final PromotionRepository promotionRepository;
    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final ShowTimeDetailSeatRepository showTimeDetailSeatRepository;
    private final TransactionRepository transactionRepository;
    private final FoodItemRepository foodItemRepository;
    private final FoodComboRepository foodComboRepository;
    private final CouponRepository couponRepository;
    private final CustomerLoyaltyRepository customerLoyaltyRepository;
    private final PointHistoryRepository pointHistoryRepository;
    private final BookingMapper bookingMapper;
    private final QRCodeService qrCodeService;
    private final EmailService emailService;
    private final com.group5.movietheater.service.PrintService printService;

    @Value("${frontend.url.base}")
    private String frontendUrlBase;

    @Override
    public byte[] generateQRCodeImage(String bookingId) throws Exception {
        Booking booking =
                bookingRepository.findById(bookingId).orElseThrow(() -> new NotFoundException(BOOKING_NOT_FOUND));

        if (booking.getStatus() != BookingStatus.PAID) {
            throw new BadRequestException("QR code only available for paid bookings");
        }

        // Lấy URL base từ cấu hình
        String qrContent = frontendUrlBase + "ticket/" + bookingId;
        return qrCodeService.generateQRCodeImage(qrContent, 250, 250);
    }

    @Override
    public Booking getBookingById(String bookingId) {
        return bookingRepository.findById(bookingId).orElseThrow(() -> new NotFoundException(BOOKING_NOT_FOUND));
    }

    @Override
    @Transactional
    public ResponseObject generateAndEmailQRCode(String bookingId) {
        try {
            // Tìm booking
            Booking booking =
                    bookingRepository.findById(bookingId).orElseThrow(() -> new NotFoundException(BOOKING_NOT_FOUND));

            // Kiểm tra trạng thái booking
            if (booking.getStatus() != BookingStatus.PAID) {
                throw new BadRequestException("QR code can only be generated for paid bookings");
            }

            // Tạo QR code từ bookingId
            byte[] qrCodeImage = qrCodeService.generateQRCodeImage(bookingId, 250, 250);

            // Tạo nội dung email chi tiết
            String emailContent = buildQREmailContent(booking);

            // Gửi email với QR code attachment
            emailService.sendEmailWithAttachment(
                    booking.getUser().getEmail(),
                    "Your Movie Ticket QR Code - " + bookingId,
                    emailContent,
                    qrCodeImage,
                    "ticket-qr-" + bookingId + ".png");

            // Fixed: Guard log statement
            if (log.isInfoEnabled()) {
                log.info(
                        "QR code sent successfully to {} for booking {}",
                        booking.getUser().getEmail(),
                        bookingId);
            }

            return new ResponseObject(
                    HttpStatus.OK.value(),
                    "QR code generated and sent to your email successfully",
                    Map.of(BOOKING_ID_KEY, bookingId, "email", booking.getUser().getEmail()));

        } catch (Exception e) {
            log.error("Failed to generate and send QR code for booking {}", bookingId, e);
            // Fixed: Preserve stack trace
            throw new RuntimeException("Failed to generate QR code: " + e.getMessage(), e);
        }
    }

    private String buildQREmailContent(Booking booking) {
        // Fixed: Initialize StringBuilder with appropriate size and optimize appends
        StringBuilder content = new StringBuilder(500);
        content.append("Dear ").append(booking.getUser().getFullName())
               .append(",\n\nYour booking has been confirmed! Please find your QR code attached.\n\nBooking Details:\n- Booking ID: ").append(booking.getBookingId())
               .append("\n- Status: ").append(booking.getStatus()).append('\n');

        if (!booking.getTickets().isEmpty()) {
            Ticket firstTicket = booking.getTickets().get(0);
            ShowtimeDetail sd = firstTicket.getShowtimeDetail();

            content.append("- Movie: ").append(sd.getShowtime().getMovie().getTitle())
                    .append("\n- Showtime: ").append(sd.getStartTime())
                    .append("\n- Room: ").append(sd.getShowtime().getCinemaRoom().getRoomName())
                    .append("\n- Seats: ")
                    .append(booking.getTickets().stream()
                            .map(t -> t.getSeat().getSeatNumber())
                            .collect(Collectors.joining(", ")))
                    .append('\n');
        }

        content.append("- Total Price: $").append(booking.getTotalPrice())
               .append("\n\nPlease present this QR code at the cinema for entry.\n\nThank you for choosing our cinema!\nMovie Theater Team");

        return content.toString();
    }

    @Override
    @Transactional
    public ResponseObject processQRScan(String bookingId, User user) {
        Booking booking =
                bookingRepository.findById(bookingId).orElseThrow(() -> new NotFoundException(BOOKING_NOT_FOUND));

        // Member flow - return ticket info
        if (isMember(user)) {
            if (booking.getStatus() != BookingStatus.PAID && booking.getStatus() != BookingStatus.USED) {
                throw new BadRequestException("Invalid booking status for viewing");
            }
            return new ResponseObject(200, "Booking details retrieved successfully", buildTicketInfo(booking));
        }

        // Employee flow - mark as used and print tickets
        if (isEmployee(user)) {
            if (booking.getStatus() != BookingStatus.PAID) {
                throw new BadRequestException("Only paid bookings can be processed");
            }

            // Cập nhật trạng thái booking thành USED
            booking.setStatus(BookingStatus.USED);
            bookingRepository.save(booking);

            // Tạo dữ liệu in vé cho từng ghế
            List<Map<String, Object>> ticketsData = generatePrintableTickets(booking);

            // Tự động in vé (có thể cần cấu hình máy in mặc định)
            try {
                List<String> availablePrinters = printService.getAvailablePrinters();
                if (!availablePrinters.isEmpty()) {
                    String defaultPrinter = availablePrinters.get(0); // Sử dụng máy in đầu tiên
                    printService.printMultipleTickets(defaultPrinter, ticketsData);
                    // Fixed: Guard log statement
                    if (log.isInfoEnabled()) {
                        log.info("Printed {} tickets for booking {}", ticketsData.size(), bookingId);
                    }
                } else {
                    if (log.isWarnEnabled()) {
                        log.warn("No printers available for booking {}", bookingId);
                    }
                }
            } catch (Exception e) {
                log.error("Failed to print tickets for booking {}", bookingId, e);
                // Không throw exception để không ảnh hưởng đến việc cập nhật trạng thái
            }

            return new ResponseObject(
                    200,
                    "Booking processed successfully",
                    Map.of(
                            BOOKING_ID_KEY,
                            bookingId,
                            STATUS_KEY,
                            "USED",
                            "ticketsPrinted",
                            ticketsData.size(),
                            "tickets",
                            ticketsData));
        }

        throw new BadRequestException("Unauthorized role for this operation");
    }

    private List<Map<String, Object>> generatePrintableTickets(Booking booking) {
        return booking.getTickets().stream()
                .map(ticket -> {
                    Map<String, Object> ticketData = new HashMap<>();
                    ticketData.put("seatNumber", ticket.getSeat().getSeatNumber());
                    ticketData.put("customerName", booking.getUser().getFullName());
                    ticketData.put(
                            "movieTitle",
                            ticket.getShowtimeDetail().getShowtime().getMovie().getTitle());
                    ticketData.put(
                            "showtime",
                            ticket.getShowtimeDetail().getStartTime().toString());
                    ticketData.put(
                            "room",
                            ticket.getShowtimeDetail()
                                    .getShowtime()
                                    .getCinemaRoom()
                                    .getRoomName());
                    ticketData.put(BOOKING_ID_KEY, booking.getBookingId());
                    return ticketData;
                })
                .toList();
    }

    private Map<String, Object> buildTicketInfo(Booking booking) {
        Map<String, Object> response = new HashMap<>();
        response.put(BOOKING_ID_KEY, booking.getBookingId());
        response.put(STATUS_KEY, booking.getStatus());
        response.put("bookingDate", booking.getBookingDate());

        if (!booking.getTickets().isEmpty()) {
            Ticket firstTicket = booking.getTickets().get(0);
            ShowtimeDetail sd = firstTicket.getShowtimeDetail();
            response.put("movie", sd.getShowtime().getMovie().getTitle());
            response.put("showtime", sd.getStartTime());
            response.put("room", sd.getShowtime().getCinemaRoom().getRoomName());
        }

        response.put(
                "seats",
                booking.getTickets().stream()
                        .map(t -> t.getSeat().getSeatNumber())
                        .toList());

        return response;
    }

    @Override
    public ResponseObject getMyBookingsByUsername(String username) {
        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND));

        List<Booking> bookings = bookingRepository.findAllByUser(user);

        List<Map<String, Object>> data = bookings.stream()
                .sorted(Comparator.comparing(Booking::getBookingDate).reversed())
                .map(booking -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put(BOOKING_ID_KEY, booking.getBookingId());
                    item.put(STATUS_KEY, booking.getStatus());
                    item.put("bookingDate", booking.getBookingDate());

                    List<Ticket> tickets = booking.getTickets();

                    // Xử lý khi không có vé (chỉ có đồ ăn)
                    List<String> seatNumbers = new ArrayList<>();
                    if (!tickets.isEmpty()) {
                        // Lấy danh sách seatNumber
                        seatNumbers = tickets.stream()
                                .map(ticket -> ticket.getSeat().getSeatNumber())
                                .toList();

                        // Lấy thông tin phim, phòng từ ticket đầu tiên
                        Ticket firstTicket = tickets.get(0);
                        ShowtimeDetail showtimeDetail = firstTicket.getShowtimeDetail();
                        item.put(
                                "movieId",
                                showtimeDetail.getShowtime().getMovie().getMovieId());
                        item.put(
                                "cinemaRoomId",
                                showtimeDetail.getShowtime().getCinemaRoom().getCinemaRoomId());
                        item.put("showtimeDetailId", showtimeDetail.getShowtimeDetailId());
                    } else {
                        // Đặt giá trị mặc định khi không có vé
                        item.put("movieId", null);
                        item.put("cinemaRoomId", null);
                        item.put("showtimeDetailId", null);
                    }

                    item.put("seatNumbers", seatNumbers);

                    List<Map<String, Object>> foods = new ArrayList<>();

                    // Fixed: Use stream to avoid object instantiation in loops
                    foods.addAll(booking.getFoodItems().stream()
                            .map(this::createFoodItemMap).toList());

                    // Fixed: Use stream to avoid object instantiation in loops
                    foods.addAll(booking.getFoodCombos().stream()
                            .map(this::createFoodComboMap).toList());

                    item.put("foods", foods);

                    // Tính tổng giá tiền
                    BigDecimal totalPrice = booking.getTotalPrice();

                    item.put(TOTAL_PRICE_KEY, totalPrice);
                    return item;
                })
                .toList();

        return new ResponseObject(200, "Lấy danh sách booking thành công", data);
    }

    @Override
    @Transactional
    public ResponseObject createBooking(String email, BookingRequest request) {
        // Kiểm tra booking chưa hoàn thành trước đó
        List<Booking> existing = bookingRepository.findAllByUserEmailAndStatusIn(
                email, List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED));
        if (!existing.isEmpty()) {
            throw new ConflictException("You already have an unfinished booking. Please complete it first.");
        }

        User user =
                userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND));

        ShowtimeDetail showtimeDetail = showtimeDetailRepository
                .findById(request.getShowtimeDetailId())
                .orElseThrow(() -> new ResourceNotFoundException("Showtime detail not found"));

        validateShowtime(showtimeDetail);
        validateSeats(request, showtimeDetail);

        // Tính tiền vé
        BigDecimal totalPrice = calculateTotalPrice2(
                request.getSeatIds().stream()
                        .map(seatId -> showTimeDetailSeatRepository
                                .findByShowtimeDetailAndSeatId(showtimeDetail, seatId)
                                .orElseThrow(() -> new ResourceNotFoundException(SEAT_NOT_FOUND_IN_SHOWTIME)))
                        .map(ShowTimeDetailSeat::getSeat)
                        .toList(),
                showtimeDetail.getBasePrice());

        // Tạo booking
        Booking booking = Booking.builder()
                .bookingId(UUID.randomUUID().toString())
                .user(user)
                .totalPrice(totalPrice) // Set the total price directly
                .status(BookingStatus.PENDING)
                .bookingDate(LocalDateTime.now())
                .confirmExpiryTime(LocalDateTime.now().plusMinutes(CONFIRM_EXPIRY_MINUTES))
                .build();

        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());

        bookingRepository.save(booking);

        // Tạo vé và cập nhật chỗ ngồi
        createTicketsAndUpdateSeats(request, showtimeDetail, booking);
        updateAvailableSeats(showtimeDetail, request.getSeatIds().size());

        // Food items and food combos are no longer handled in this method
        // Use createFoodOnlyBooking method to add food to a booking

        return new ResponseObject(
                HttpStatus.OK.value(),
                "Booking created successfully. Please confirm within " + CONFIRM_EXPIRY_MINUTES + " minutes.",
                Map.of(
                        BOOKING_ID_KEY, booking.getBookingId(),
                        TOTAL_PRICE_KEY, totalPrice,
                        "confirmExpiryTime", booking.getConfirmExpiryTime(),
                        "remainingMinutes",
                                Duration.between(LocalDateTime.now(), booking.getConfirmExpiryTime())
                                        .toMinutes()));
    }

    @Override
    public ResponseObject createFoodOnlyBooking(String email, FoodOnlyBookingRequest request, String bookingId) {
        User user =
                userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND));

        Booking booking;
        boolean isExistingBooking = false;

        // Check if bookingId is provided and exists
        if (bookingId != null && !bookingId.isEmpty()) {
            // Try to find the booking with the provided ID
            Optional<Booking> existingBooking = bookingRepository.findById(bookingId);

            if (existingBooking.isPresent()) {
                booking = existingBooking.get();
                isExistingBooking = true;

                // Ensure the booking belongs to the user
                if (!booking.getUser().getEmail().equals(email)) {
                    throw new BadRequestException("The booking does not belong to this user");
                }

                // Initialize food lists if they're null
                if (booking.getFoodItems() == null) {
                    booking.setFoodItems(new ArrayList<>());
                }
                if (booking.getFoodCombos() == null) {
                    booking.setFoodCombos(new ArrayList<>());
                }
            } else {
                // BookingId provided but not found, create a new booking
                booking = createNewBooking(user);
            }
        } else {
            // No bookingId provided, check if user has unfinished bookings
            List<Booking> existing = bookingRepository.findAllByUserEmailAndStatusIn(
                    email, List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED));
            if (!existing.isEmpty()) {
                throw new ConflictException("You already have an unfinished booking. Please complete it first.");
            }

            // Create a new booking
            booking = createNewBooking(user);
        }

        // Add food items to the booking
        if (request.getFoodItems() != null && !request.getFoodItems().isEmpty()) {
            // Fixed: Use stream to avoid object instantiation in loops
            List<BookingFoodItem> foodItems = request.getFoodItems().stream()
                    .map(itemRequest -> {
                        FoodItem item = foodItemRepository
                                .findActiveById(itemRequest.getFoodItemId())
                                .orElseThrow(() -> new ResourceNotFoundException("Food item not found"));

                        if (item.getQuantityAvailable() < itemRequest.getQuantity()) {
                            throw new BadRequestException("Not enough quantity for food item: " + item.getName());
                        }

                        BookingFoodItem bfi = new BookingFoodItem();
                        bfi.setBooking(booking);
                        bfi.setFoodItem(item);
                        bfi.setQuantity(itemRequest.getQuantity());
                        return bfi;
                    }).toList();
            booking.getFoodItems().addAll(foodItems);
        }

        // Add food combos to the booking with quantity check
        if (request.getFoodCombos() != null && !request.getFoodCombos().isEmpty()) {
            // Fixed: Use stream to avoid object instantiation in loops
            List<BookingFoodCombo> foodCombos = request.getFoodCombos().stream()
                    .map(comboRequest -> {
                        FoodCombo combo = foodComboRepository
                                .findActiveById(comboRequest.getComboId())
                                .orElseThrow(() -> new ResourceNotFoundException("Combo not found"));

                        if (combo.isLimitedQuantity()
                                && (combo.getQuantityAvailable() == null
                                || combo.getQuantityAvailable() < comboRequest.getQuantity())) {
                            throw new BadRequestException("Not enough quantity for combo: " + combo.getName());
                        }

                        BookingFoodCombo bfc = new BookingFoodCombo();
                        bfc.setBooking(booking);
                        bfc.setCombo(combo);
                        bfc.setQuantity(comboRequest.getQuantity());
                        return bfc;
                    }).toList();
            booking.getFoodCombos().addAll(foodCombos);
        }

        // Calculate total price and save
        BigDecimal totalPrice = calculateBookingTotalPrice(booking);
        booking.setTotalPrice(totalPrice);
        bookingRepository.save(booking);

        String message = isExistingBooking ? "Food added to existing booking" : "Food-only booking created";

        return new ResponseObject(
                HttpStatus.CREATED.value(),
                message,
                Map.of(
                        BOOKING_ID_KEY, booking.getBookingId(),
                        "confirmExpiryTime", booking.getConfirmExpiryTime(),
                        TOTAL_PRICE_KEY, totalPrice));
    }

    // Helper method to create a new booking
    private Booking createNewBooking(User user) {
        Booking booking = new Booking();
        booking.setBookingId(UUID.randomUUID().toString());
        booking.setUser(user);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);
        booking.setConfirmExpiryTime(LocalDateTime.now().plusMinutes(CONFIRM_EXPIRY_MINUTES));
        booking.setFoodItems(new ArrayList<>());
        booking.setFoodCombos(new ArrayList<>());
        booking.setPromotion(null);
        return booking;
    }

    @Override
    public ResponseObject getPendingBooking(User authUser) {
        String email = authUser.getEmail();
        User user =
                userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND));

        Booking booking = bookingRepository
                .findFirstByUserAndStatus(user, BookingStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("No pending booking found"));

        // Kiểm tra thời hạn confirm
        if (LocalDateTime.now().isAfter(booking.getConfirmExpiryTime())) {
            cancelExpiredBooking(booking);
            throw new ConflictException("Confirmation time expired. Please book again.");
        }

        //        long remainingSeconds = Duration.between(LocalDateTime.now(),
        // booking.getConfirmExpiryTime()).getSeconds();

        // Tính lại tổng giá (bao gồm vé + food items + combos + promotion)
        BigDecimal recalculatedTotal = calculateBookingTotalWithPromotion(booking, booking.getPromotion());

        // Chuẩn bị response - FIX: Use the injected instance instead of static call
        BookingPreviewResponse response = bookingMapper.toPreviewResponse(booking, authUser);
        response.setTotalPrice(recalculatedTotal);

        return new ResponseObject(HttpStatus.OK.value(), "Pending booking preview fetched successfully", response);
    }



    @Override
    @Transactional
    public ResponseObject confirmBooking(
            String email, Long promotionId, String couponCode, String phone, Integer pointsToUse) {
        // Step 1: Xác thực người dùng
        User currentUser = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));

        // Step 2: Kiểm tra booking đang chờ xác nhận
        Booking booking = bookingRepository
                .findFirstByUserAndStatus(currentUser, BookingStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy booking chờ xác nhận"));

        // Step 3: Kiểm tra thời hạn xác nhận
        if (LocalDateTime.now().isAfter(booking.getConfirmExpiryTime())) {
            cancelExpiredBooking(booking);
            throw new ConflictException("Đã quá thời hạn xác nhận. Vui lòng đặt lại");
        }

        // Step 4: Xử lý thông tin khách hàng
        BookingCustomerInfo customerInfo = processCustomerInfo(currentUser, phone);

        // Step 5: Áp dụng khuyến mãi/coupon
        DiscountApplicationResult discountResult = applyDiscounts(promotionId, couponCode);

        // Step 5.5: Xử lý sử dụng điểm tích lũy (nếu có)
        BigDecimal pointsDiscount = BigDecimal.ZERO;
        if (pointsToUse != null && pointsToUse > 0) {
            pointsDiscount = handleLoyaltyPoints(customerInfo.getCustomer(), pointsToUse, booking);
        }

        // Step 5.6: Áp dụng giảm giá theo Loyalty Tier (nếu là member)
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        String loyaltyTierName = null;

        if (customerInfo.isMember()) {
            // Kiểm tra user có đủ điểm để có hạng không
            CustomerLoyalty loyalty = customerLoyaltyRepository
                    .findByUser(customerInfo.getCustomer())
                    .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_POINTS_NOT_FOUND));

            // CHỈ tính discount nếu có hạng (currentTier != null) VÀ điểm hiện tại >= ngưỡng của hạng
            if (loyalty.getCurrentTier() != null
                    && loyalty.getCurrentPoints() >= loyalty.getCurrentTier().getThresholdPoints()) {

                loyaltyTierName = loyalty.getCurrentTier().getTierName();
                loyaltyDiscount = calculateLoyaltyDiscount(booking, loyalty.getCurrentTier());
            }
        }

        // Step 6: Cập nhật thông tin booking
        updateBookingInfo(booking, currentUser, customerInfo, discountResult);

        // Step 7: Tính toán giá
        BigDecimal finalPrice = calculateFinalPrice(
                booking, discountResult.getPromotion(), discountResult.getCoupon(), pointsDiscount, loyaltyDiscount);

        booking.setTotalPrice(finalPrice);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentExpiryTime(LocalDateTime.now().plusMinutes(PAYMENT_EXPIRY_MINUTES));

        // Step 8: Lưu booking
        bookingRepository.save(booking);

        // Step 9: Chuẩn bị response
        return buildConfirmationResponse(
                booking, customerInfo, finalPrice, pointsToUse, loyaltyTierName, loyaltyDiscount);
    }

    @Override
    @Transactional
    public ResponseObject GetPriceBeforeConfirm(
            String email, Long promotionId, String couponCode, String phone, Integer pointsToUse) {
        // Step 1: Xác thực người dùng
        User currentUser = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));

        // Step 2: Kiểm tra booking đang chờ xác nhận
        Booking booking = bookingRepository
                .findFirstByUserAndStatus(currentUser, BookingStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy booking chờ xác nhận"));

        // Step 4: Xử lý thông tin khách hàng
        BookingCustomerInfo customerInfo = processCustomerInfo(currentUser, phone);

        // Step 5: Áp dụng khuyến mãi/coupon
        DiscountApplicationResult discountResult = applyDiscounts(promotionId, couponCode);

        // Step 5.5: Xử lý sử dụng điểm tích lũy (nếu có)
        BigDecimal pointsDiscount = BigDecimal.ZERO;
        if (pointsToUse != null && pointsToUse > 0) {
            pointsDiscount = handleLoyaltyPoints(customerInfo.getCustomer(), pointsToUse, booking);
        }

        // Step 5.6: Áp dụng giảm giá theo Loyalty Tier (nếu là member)
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;

        if (customerInfo.isMember()) {
            // Kiểm tra user có đủ điểm để có hạng không
            CustomerLoyalty loyalty = customerLoyaltyRepository
                    .findByUser(customerInfo.getCustomer())
                    .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_POINTS_NOT_FOUND));

            // CHỈ tính discount nếu có hạng (currentTier != null) VÀ điểm hiện tại >= ngưỡng của hạng
            if (loyalty.getCurrentTier() != null
                    && loyalty.getCurrentPoints() >= loyalty.getCurrentTier().getThresholdPoints()) {

                loyaltyDiscount = calculateLoyaltyDiscount(booking, loyalty.getCurrentTier());
            }
        }
        // Step 7: Tính toán giá
        BigDecimal finalPrice = calculateFinalPrice(
                booking, discountResult.getPromotion(), discountResult.getCoupon(), pointsDiscount, loyaltyDiscount);

        // Step 9: Chuẩn bị response
        return PriceResponse(finalPrice);
    }

    private BigDecimal calculateLoyaltyDiscount(Booking booking, LoyaltyTier tier) {

        if (tier == null) {
            return BigDecimal.ZERO; // Không giảm giá nếu không có hạng
        }

        BigDecimal subtotal = calculateBookingTotalPrice(booking);
        return subtotal.multiply(BigDecimal.valueOf(tier.getDiscountPercentage()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal handleLoyaltyPoints(User customer, Integer pointsToUse, Booking booking) {
        // Kiểm tra user có phải là member không
        if (!isMember(customer)) {
            throw new BadRequestException("Chỉ thành viên mới được sử dụng điểm tích lũy");
        }

        // 2. Lấy thông điểm hiện có
        CustomerLoyalty loyalty = customerLoyaltyRepository
                .findByUser(customer)
                .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_POINTS_NOT_FOUND));

        // 3. Validate điểm
        if (pointsToUse > loyalty.getCurrentPoints()) {
            throw new BadRequestException("Số điểm sử dụng vượt quá số điểm hiện có");
        }

        if (pointsToUse <= 0) {
            throw new BadRequestException("Số điểm phải lớn hơn 0");
        }

        // Tính tổng giá trước khi áp dụng điểm
        BigDecimal subtotal = calculateBookingTotalPrice(booking);
        BigDecimal minTotal = new BigDecimal("10000"); // Giá tối thiểu

        // Tính số điểm tối đa có thể sử dụng mà không làm totalPrice < 10,000
        BigDecimal maxDiscountAllowed = subtotal.subtract(minTotal).max(BigDecimal.ZERO);
        int maxPointsAllowed = maxDiscountAllowed
                .divide(BigDecimal.valueOf(1000), 0, RoundingMode.DOWN)
                .intValue();

        // Điều chỉnh số điểm sử dụng nếu cần
        int actualPointsToUse = Math.min(pointsToUse, maxPointsAllowed);
        int remainingPoints = pointsToUse - actualPointsToUse;

        // Nếu có điểm thừa, cộng lại vào user
        if (remainingPoints > 0) {
            loyalty.setCurrentPoints(loyalty.getCurrentPoints() - actualPointsToUse);
            customerLoyaltyRepository.save(loyalty);

            // Ghi log hoặc thông báo về điểm thừa
            log.info("Điểm thừa đã được hoàn lại: {} điểm", remainingPoints);
        } else {
            // Trừ điểm như bình thường
            loyalty.setCurrentPoints(loyalty.getCurrentPoints() - actualPointsToUse);
            customerLoyaltyRepository.save(loyalty);
        }

        // Tính giá trị giảm giá thực tế (1 điểm = 1000 VND)
        BigDecimal discountValue = BigDecimal.valueOf(actualPointsToUse * 1000);

        // Lưu số điểm đã dùng thực tế vào booking
        booking.setPointsUsed(actualPointsToUse);

        // Ghi lịch sử sử dụng điểm
        PointHistory pointHistory = new PointHistory();
        pointHistory.setType("USE_FOR_BOOKING");
        pointHistory.setAmount(-actualPointsToUse);
        pointHistory.setBooking(booking);
        pointHistory.setDateTime(LocalDateTime.now());
        pointHistory.setUser(customer);
        pointHistoryRepository.save(pointHistory);

        return discountValue;
    }

    private void updateBookingInfo(
            Booking booking,
            User currentUser,
            BookingCustomerInfo customerInfo,
            DiscountApplicationResult discountResult) {
        // Tracking người tạo và xác nhận
        if (booking.getCreatedBy() == null) {
            booking.setCreatedBy(currentUser.getUserId());
        }
        booking.setConfirmedBy(currentUser.getUserId());

        // Thông tin khách hàng
        booking.setUser(customerInfo.getCustomer());
        booking.setCustomerPhone(customerInfo.getCustomerPhone());

        // Chỉ set customerId nếu là member
        if (customerInfo.isMember()) {
            booking.setCustomerId(customerInfo.getCustomer().getUserId());
        }

        // Cập nhật kênh đặt
        booking.setChannel(isEmployee(currentUser) ? BookingChannel.OFFLINE : BookingChannel.ONLINE);

        // Cập nhật khuyến mãi
        booking.setPromotion(discountResult.getPromotion());
        booking.setCoupon(discountResult.getCoupon());
    }

    private BookingCustomerInfo processCustomerInfo(User currentUser, String phone) {
        boolean isEmployee = isEmployee(currentUser);
        User customer = currentUser;
        boolean isMember = isMember(currentUser);
        String customerPhone = null;

        // Nếu là employee và có nhập số điện thoại
        if (isEmployee && phone != null && !phone.isEmpty()) {
            try {
                customer = userRepository.findByPhone(phone).orElse(currentUser);
                isMember = isMember(customer);
                customerPhone = phone;
            } catch (Exception e) {
                // Nếu không tìm thấy user với số điện thoại, vẫn cho phép nhưng không tích điểm
                customerPhone = phone;
            }
        }

        return new BookingCustomerInfo(customer, isMember, customerPhone);
    }

    // ========== CÁC PHƯƠNG THỨC HỖ TRỢ ==========

    private DiscountApplicationResult applyDiscounts(Long promotionId, String couponCode) {
        Promotion promotion = null;
        Coupon coupon = null;

        if (promotionId != null) {
            promotion = promotionRepository
                    .findById(promotionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khuyến mãi"));
        }

        if (couponCode != null && !couponCode.isBlank()) {
            coupon = couponRepository
                    .findByCode(couponCode)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy coupon: " + couponCode));
            validateCoupon(coupon);
        }

        if (promotion != null && coupon != null) {
            throw new BadRequestException("Chỉ được áp dụng 1 loại giảm giá");
        }

        return new DiscountApplicationResult(promotion, coupon);
    }

    private ResponseObject buildConfirmationResponse(
            Booking booking,
            BookingCustomerInfo info,
            BigDecimal finalPrice,
            Integer pointsUsed,
            String loyaltyTierName,
            BigDecimal loyaltyDiscount) {
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("bookingId", booking.getBookingId());
        responseData.put("paymentExpiryTime", booking.getPaymentExpiryTime());
        responseData.put(
                "remainingMinutes",
                Duration.between(LocalDateTime.now(), booking.getPaymentExpiryTime())
                        .toMinutes());
        responseData.put(TOTAL_PRICE_KEY, finalPrice);

        if (pointsUsed != null && pointsUsed > 0) {
            responseData.put("pointsUsed", pointsUsed);
            responseData.put("pointsDiscount", pointsUsed * 1000);
        }

        if (loyaltyTierName != null) {
            responseData.put("loyaltyTier", loyaltyTierName);
            responseData.put("loyaltyDiscount", loyaltyDiscount);
        }

        if (isMember(info.getCustomer())) {
            responseData.put(
                    "customerInfo",
                    Map.of(
                            "customerId", info.getCustomer().getUserId(),
                            "phone", info.getCustomer().getPhone(),
                            "name", info.getCustomer().getFullName()));
        }

        String message = "Xác nhận booking thành công";
        return new ResponseObject(HttpStatus.OK.value(), message, responseData);
    }

    private ResponseObject PriceResponse(BigDecimal finalPrice) {

        Map<String, Object> responseData = new HashMap<>();

        responseData.put(TOTAL_PRICE_KEY, finalPrice);

        String message = "Get priceBooking thành công";
        return new ResponseObject(HttpStatus.OK.value(), message, responseData);
    }

    // Helper methods
    private boolean isMember(User user) {
        return user.getRoles().stream().anyMatch(role -> PredefinedRole.MEMBER_ROLE.equals(role.getName()));
    }

    private boolean isEmployee(User user) {
        return user.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName()));
    }

    private void validateCoupon(Coupon coupon) {
        if (!coupon.isStatus()) {
            throw new BadRequestException("Coupon đã bị vô hiệu hóa");
        }
        if (coupon.getExpirationDate() != null && LocalDateTime.now().isAfter(coupon.getExpirationDate())) {
            throw new BadRequestException("Coupon đã hết hạn");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon đã hết lượt sử dụng");
        }
    }
    /**
     * Tính toán giá cuối cùng sau khi áp dụng tất cả các loại giảm giá
     */
    private BigDecimal calculateFinalPrice(
            Booking booking,
            Promotion promotion,
            Coupon coupon,
            BigDecimal pointsDiscount,
            BigDecimal loyaltyDiscount) {
        // 1. Tính tổng giá vé
        BigDecimal ticketTotal = calculateTicketTotal(booking.getTickets());

        // 2. Tính tổng giá đồ ăn
        BigDecimal foodTotal = calculateFoodTotal(booking.getFoodItems(), booking.getFoodCombos());

        // 3. Tổng giá trước giảm giá
        BigDecimal subtotal = ticketTotal.add(foodTotal);

        // 4. Áp dụng giảm giá từ khuyến mãi hoặc coupon (chỉ áp dụng 1 trong 2)
        BigDecimal discountAmount = calculateDiscountAmount(subtotal, promotion, coupon);

        // 5. Tính giá sau khi áp dụng khuyến mãi/coupon
        BigDecimal priceAfterDiscount = subtotal.subtract(discountAmount).max(BigDecimal.ZERO);

        // 6. Áp dụng giảm giá từ điểm (nếu có)
        BigDecimal priceAfterPoints =
                priceAfterDiscount.subtract(pointsDiscount).max(BigDecimal.ZERO);

        // 7. Áp dụng giảm giá từ Loyalty Tier (nếu có)
        BigDecimal finalPrice = priceAfterPoints.subtract(loyaltyDiscount).max(BigDecimal.ZERO);

        // Đảm bảo giá cuối cùng không dưới 10,000 VND
        return finalPrice.max(new BigDecimal("10000")).setScale(0, RoundingMode.HALF_UP);
    }

    // ========== CÁC PHƯƠNG THỨC HỖ TRỢ ==========

    private BigDecimal calculateTicketTotal(List<Ticket> tickets) {
        return tickets.stream()
                .map(ticket -> calculateSeatPrice(
                        ticket.getSeat(), ticket.getShowtimeDetail().getBasePrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateFoodTotal(List<BookingFoodItem> foodItems, List<BookingFoodCombo> foodCombos) {
        BigDecimal itemsTotal = foodItems.stream()
                .map(item -> item.getFoodItem().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal combosTotal = foodCombos.stream()
                .map(combo -> combo.getCombo().getPrice().multiply(BigDecimal.valueOf(combo.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return itemsTotal.add(combosTotal);
    }

    private BigDecimal calculateDiscountAmount(BigDecimal subtotal, Promotion promotion, Coupon coupon) {
        BigDecimal discount = BigDecimal.ZERO;

        // Ưu tiên áp dụng promotion trước
        if (promotion != null) {
            discount = applyPromotionDiscount(subtotal, promotion);
        }
        // Nếu không có promotion thì áp dụng coupon
        else if (coupon != null) {
            discount = applyCouponDiscount(subtotal, coupon);
        }

        return discount;
    }

    private BigDecimal applyPromotionDiscount(BigDecimal amount, Promotion promotion) {
        return amount.multiply(promotion.getDiscountValue().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
    }

    private BigDecimal applyCouponDiscount(BigDecimal amount, Coupon coupon) {
        // Coupon luôn là giảm giá phần trăm
        return amount.multiply(coupon.getDiscountValue().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
    }

    @Override
    @Transactional
    public ResponseObject cancelPendingBooking(String email) {
        User currentUser =
                userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Booking booking = bookingRepository
                .findFirstByStatusInAndUserOrCreatedByOrderByBookingDateDesc(
                        List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED), currentUser, currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("No active booking found"));

        cancelBooking(booking);

        return new ResponseObject(HttpStatus.OK.value(), "Booking canceled successfully", null);
    }



    // ========== PRIVATE METHODS ==========

    private void validateShowtime(ShowtimeDetail showtimeDetail) {
        if (showtimeDetail.getShowtime().isDeleted()) {
            throw new ConflictException("Showtime has been deleted");
        }
        if (showtimeDetail.getStartTime().isBefore(LocalDateTime.now())) {
            throw new ConflictException("Cannot book for past showtime");
        }
    }

    private void validateSeats(BookingRequest request, ShowtimeDetail showtimeDetail) {
        if (showtimeDetail.getAvailableSeats() < request.getSeatIds().size()) {
            throw new ConflictException("Not enough available seats");
        }

        List<ShowTimeDetailSeat> detailSeats = request.getSeatIds().stream()
                .map(seatId -> showTimeDetailSeatRepository
                        .findByShowtimeDetailAndSeatId(showtimeDetail, seatId)
                        .orElseThrow(() -> new ResourceNotFoundException(SEAT_NOT_FOUND_IN_SHOWTIME)))
                .toList();

        if (detailSeats.stream().anyMatch(ds -> ds.getSeatStatus() != SeatStatus.AVAILABLE)) {
            throw new ConflictException("One or more seats are not available");
        }

        CinemaRoom showtimeRoom = showtimeDetail.getShowtime().getCinemaRoom();
        for (ShowTimeDetailSeat ds : detailSeats) {
            if (!ds.getSeat().getCinemaRoom().getCinemaRoomId().equals(showtimeRoom.getCinemaRoomId())) {
                throw new ConflictException("Seat does not belong to this cinema room");
            }
        }
    }

    private void createTicketsAndUpdateSeats(BookingRequest request, ShowtimeDetail showtimeDetail, Booking booking) {
        request.getSeatIds().forEach(seatId -> {
            ShowTimeDetailSeat detailSeat = showTimeDetailSeatRepository
                    .findByShowtimeDetailAndSeatId(showtimeDetail, seatId)
                    .orElseThrow(() -> new ResourceNotFoundException(SEAT_NOT_FOUND));

            // Tạo vé
            ticketRepository.save(Ticket.builder()
                    .seat(detailSeat.getSeat())
                    .showtimeDetail(showtimeDetail)
                    .booking(booking)
                    .price(calculateSeatPrice(detailSeat.getSeat(), showtimeDetail.getBasePrice()))
                    .build());

            // Cập nhật trạng thái ghế
            detailSeat.setSeatStatus(SeatStatus.BOOKING);
            showTimeDetailSeatRepository.save(detailSeat);
        });
    }

    private void updateAvailableSeats(ShowtimeDetail showtimeDetail, int bookedSeats) {
        showtimeDetail.setAvailableSeats(showtimeDetail.getAvailableSeats() - bookedSeats);
        showtimeDetailRepository.save(showtimeDetail);
    }

    private void cancelBooking(Booking booking) {
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Check if booking has tickets
        if (booking.getTickets() != null && !booking.getTickets().isEmpty()) {
            // Trả lại trạng thái ghế
            booking.getTickets().forEach(ticket -> {
                ShowTimeDetailSeat detailSeat = showTimeDetailSeatRepository
                        .findByShowtimeDetailAndSeatId(
                                ticket.getShowtimeDetail(), ticket.getSeat().getId())
                        .orElseThrow(() -> new ResourceNotFoundException(SEAT_NOT_FOUND));
                detailSeat.setSeatStatus(SeatStatus.AVAILABLE);
                showTimeDetailSeatRepository.save(detailSeat);
            });

            // Cập nhật số ghế trống
            ShowtimeDetail showtimeDetail = booking.getTickets().get(0).getShowtimeDetail();
            showtimeDetail.setAvailableSeats(
                    showtimeDetail.getAvailableSeats() + booking.getTickets().size());
            showtimeDetailRepository.save(showtimeDetail);
        }

        // Hoàn điểm nếu đã sử dụng
        if (booking.getPointsUsed() != null && booking.getPointsUsed() > 0) {
            CustomerLoyalty loyalty = customerLoyaltyRepository
                    .findByUser(booking.getUser())
                    .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_POINTS_NOT_FOUND));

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

    private void cancelExpiredBooking(Booking booking) {
        booking.setStatus(BookingStatus.EXPIRED);
        bookingRepository.save(booking);

        // Check if booking has tickets
        if (booking.getTickets() != null && !booking.getTickets().isEmpty()) {
            // Trả lại trạng thái ghế
            booking.getTickets().forEach(ticket -> {
                ShowTimeDetailSeat detailSeat = showTimeDetailSeatRepository
                        .findByShowtimeDetailAndSeatId(
                                ticket.getShowtimeDetail(), ticket.getSeat().getId())
                        .orElseThrow(() -> new ResourceNotFoundException(SEAT_NOT_FOUND));
                detailSeat.setSeatStatus(SeatStatus.AVAILABLE);
                showTimeDetailSeatRepository.save(detailSeat);
            });

            // Cập nhật số ghế trống
            ShowtimeDetail showtimeDetail = booking.getTickets().get(0).getShowtimeDetail();
            showtimeDetail.setAvailableSeats(
                    showtimeDetail.getAvailableSeats() + booking.getTickets().size());
            showtimeDetailRepository.save(showtimeDetail);
        }

        // Thêm phần hoàn điểm (giống như trong cancelBooking)
        if (booking.getPointsUsed() != null && booking.getPointsUsed() > 0) {
            CustomerLoyalty loyalty = customerLoyaltyRepository
                    .findByUser(booking.getUser())
                    .orElseThrow(() -> new ResourceNotFoundException(LOYALTY_POINTS_NOT_FOUND));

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

    private BigDecimal calculateSeatPrice(Seat seat, BigDecimal basePrice) {
        return seat.getType() == SeatType.VIP ? basePrice.multiply(BigDecimal.valueOf(1.3)) : basePrice;
    }

    private BigDecimal calculateTotalPrice(List<Seat> seats, BigDecimal basePrice, Promotion promotion) {
        BigDecimal total = seats.stream()
                .map(seat -> calculateSeatPrice(seat, basePrice))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (promotion != null) {
            BigDecimal discount = total.multiply(
                    promotion.getDiscountValue().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));

            total = total.subtract(discount).max(BigDecimal.ZERO);
        }

        return total.setScale(0, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTotalPrice2(List<Seat> seats, BigDecimal basePrice) {
        return calculateTotalPrice(seats, basePrice, null);
    }

    private BigDecimal calculateBookingTotalWithPromotion(Booking booking, Promotion promotion) {
        // Tính giá vé
        BigDecimal ticketTotal = booking.getTickets().stream()
                .map(t -> calculateSeatPrice(t.getSeat(), t.getShowtimeDetail().getBasePrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tính giá food items
        BigDecimal foodItemTotal = booking.getFoodItems().stream()
                .map(item -> item.getFoodItem().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tính giá food combos
        BigDecimal comboTotal = booking.getFoodCombos().stream()
                .map(combo -> combo.getCombo().getPrice().multiply(BigDecimal.valueOf(combo.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tổng toàn bộ đơn
        BigDecimal total = ticketTotal.add(foodItemTotal).add(comboTotal);

        if (promotion != null) {
            BigDecimal minimumOrder = promotion.getMinimumOrderValue();

            if (minimumOrder != null && minimumOrder.compareTo(BigDecimal.ZERO) > 0) {
                // Compare total before discount
                BigDecimal totalBeforeDiscount = ticketTotal.add(foodItemTotal).add(comboTotal);
                if (totalBeforeDiscount.compareTo(minimumOrder) < 0) {
                    throw new BadRequestException("Đơn hàng không đủ giá trị tối thiểu để áp dụng khuyến mãi.");
                }
            }

            BigDecimal discount = total.multiply(
                    promotion.getDiscountValue().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            total = total.subtract(discount).max(BigDecimal.ZERO);
        }

        return total.setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateBookingTotalPrice(Booking booking) {
        BigDecimal ticketTotal = booking.getTickets().stream()
                .map(t -> calculateSeatPrice(t.getSeat(), t.getShowtimeDetail().getBasePrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal foodItemTotal = booking.getFoodItems().stream()
                .map(item -> item.getFoodItem().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal comboTotal = booking.getFoodCombos().stream()
                .map(combo -> combo.getCombo().getPrice().multiply(BigDecimal.valueOf(combo.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal total = ticketTotal.add(foodItemTotal).add(comboTotal);
        return total.setScale(0, RoundingMode.HALF_UP);
    }

    @Override
    public ResponseObject getLatestPaidBooking(String email) {
        User user =
                userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Optional<Booking> latestPaidBookingOpt;
        
        // Kiểm tra nếu user là employee
        if (isEmployee(user)) {
            // Đối với employee: tìm booking mà họ đã tạo hoặc xác nhận
            latestPaidBookingOpt = bookingRepository.findFirstByStatusAndUserOrCreatedByOrConfirmedBy(
                BookingStatus.PAID, user, user.getUserId(), user.getUserId());
        } else {
            // Đối với member: tìm booking theo user như cũ
            latestPaidBookingOpt = bookingRepository.findFirstByUserAndStatusOrderByBookingDateDesc(user, BookingStatus.PAID);
        }

        if (latestPaidBookingOpt.isEmpty()) {
            return new ResponseObject(HttpStatus.NOT_FOUND.value(), "No paid booking found", null);
        }

        Booking booking = latestPaidBookingOpt.get();

        // Chuẩn bị dữ liệu response chi tiết
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("bookingId", booking.getBookingId());
        responseData.put("status", booking.getStatus());
        responseData.put("bookingDate", booking.getBookingDate());
        responseData.put("paidDate", getPaidDate(booking)); // Lấy thời gian thanh toán

        // Thêm thông tin về người tạo/xác nhận booking (cho employee)
        if (isEmployee(user)) {
            responseData.put("bookingChannel", booking.getChannel());
            if (booking.getCreatedBy() != null) {
                responseData.put("createdBy", booking.getCreatedBy());
            }
            if (booking.getConfirmedBy() != null) {
                responseData.put("confirmedBy", booking.getConfirmedBy());
            }
            // Thông tin khách hàng (nếu booking được đặt cho khách hàng khác)
            if (!booking.getUser().getUserId().equals(user.getUserId())) {
                responseData.put("customerInfo", Map.of(
                    "customerId", booking.getUser().getUserId(),
                    "customerName", booking.getUser().getFullName(),
                    "customerPhone", booking.getCustomerPhone() != null ? booking.getCustomerPhone() : booking.getUser().getPhone()
                ));
            }
        }

        // Thông tin phim (nếu có vé)
        if (!booking.getTickets().isEmpty()) {
            ShowtimeDetail showtimeDetail = booking.getTickets().get(0).getShowtimeDetail();
            Map<String, Object> movieInfo = new HashMap<>();
            movieInfo.put("movieId", showtimeDetail.getShowtime().getMovie().getMovieId());
            movieInfo.put("movieTitle", showtimeDetail.getShowtime().getMovie().getTitle());
            movieInfo.put(
                    "roomName", showtimeDetail.getShowtime().getCinemaRoom().getRoomName());
            movieInfo.put("startTime", showtimeDetail.getStartTime());
            responseData.put("movieInfo", movieInfo);
        }

        // Thông tin vé
        if (!booking.getTickets().isEmpty()) {
            List<Map<String, Object>> ticketsInfo = booking.getTickets().stream()
                    .sorted(Comparator.comparing(t -> t.getSeat().getSeatNumber()))
                    .map(ticket -> {
                        Map<String, Object> ticketInfo = new HashMap<>();
                        ticketInfo.put("seatId", ticket.getSeat().getId());
                        ticketInfo.put("seatNumber", ticket.getSeat().getSeatNumber());
                        ticketInfo.put("type", ticket.getSeat().getType());
                        ticketInfo.put("price", ticket.getPrice());
                        return ticketInfo;
                    })
                    .toList();
            responseData.put("tickets", ticketsInfo);
        }

        // Thông tin đồ ăn
        List<Map<String, Object>> foodItems = booking.getFoodItems().stream()
                .map(item -> {
                    Map<String, Object> foodItem = new HashMap<>();
                    foodItem.put(NAME_KEY, item.getFoodItem().getName());
                    foodItem.put(QUANTITY_KEY, item.getQuantity());
                    foodItem.put("unitPrice", item.getFoodItem().getPrice());
                    foodItem.put(TOTAL_PRICE_KEY, item.getFoodItem().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                    return foodItem;
                })
                .collect(Collectors.toList());

        List<Map<String, Object>> foodCombos = booking.getFoodCombos().stream()
                .map(combo -> {
                    Map<String, Object> foodCombo = new HashMap<>();
                    foodCombo.put(NAME_KEY, combo.getCombo().getName());
                    foodCombo.put(QUANTITY_KEY, combo.getQuantity());
                    foodCombo.put("unitPrice", combo.getCombo().getPrice());
                    foodCombo.put(TOTAL_PRICE_KEY, combo.getCombo().getPrice().multiply(BigDecimal.valueOf(combo.getQuantity())));
                    return foodCombo;
                })
                .collect(Collectors.toList());

        if (!foodItems.isEmpty()) {
            responseData.put("foodItems", foodItems);
        }

        if (!foodCombos.isEmpty()) {
            responseData.put("foodCombos", foodCombos);
        }

        // Thông tin giao dịch
        Optional<Transaction> transactionOpt = transactionRepository.findByBooking(booking);
        transactionOpt.ifPresent(transaction -> {
            Map<String, Object> transactionInfo = new HashMap<>();
            transactionInfo.put("transactionId", transaction.getTransactionId());
            transactionInfo.put("paymentMethod", transaction.getType());
            transactionInfo.put("paymentDate", transaction.getTransactionDate());
            responseData.put("transaction", transactionInfo);
        });

        // Thông tin tổng
        responseData.put("subtotal", calculateBookingTotalPrice(booking));

        // Giảm giá (nếu có)
        if (booking.getPromotion() != null) {
            responseData.put(
                    "promotion",
                    Map.of(
                            "name", booking.getPromotion().getDiscountType().name(),
                            "discount", booking.getPromotion().getDiscountValue()));
        }

        if (booking.getCoupon() != null) {
            responseData.put(
                    "coupon",
                    Map.of(
                            "code", booking.getCoupon().getCode(),
                            "discount", booking.getCoupon().getDiscountValue()));
        }

        if (booking.getPointsUsed() != null && booking.getPointsUsed() > 0) {
            responseData.put("pointsUsed", booking.getPointsUsed());
            responseData.put("pointsDiscount", booking.getPointsUsed() * 1000);
        }

        responseData.put("totalPrice", booking.getTotalPrice());

        return new ResponseObject(
                HttpStatus.OK.value(), "Latest paid booking details retrieved successfully", responseData);
    }

    private LocalDateTime getPaidDate(Booking booking) {
        return transactionRepository
                .findByBooking(booking)
                .map(Transaction::getTransactionDate)
                .orElse(booking.getBookingDate());
    }

    @Override
    public ResponseEntity<ResponseObject> getApplicablePromotionsForPendingBooking(User user, User employee) {

        User bookingUser = (employee != null) ? employee : user;

        Booking pendingBooking = bookingRepository
                .findTopByUserAndStatusOrderByBookingDateDesc(bookingUser, BookingStatus.PENDING)
                .orElseThrow(() -> new NotFoundException("No pending booking found"));

        BigDecimal ticketTotal = calculateTicketTotal(pendingBooking.getTickets());
        BigDecimal foodTotal = calculateFoodTotal(pendingBooking.getFoodItems(), pendingBooking.getFoodCombos());
        BigDecimal grandTotal = ticketTotal.add(foodTotal);

        boolean isMember = isMember(user); // Use existing helper

        List<BookingPreviewResponse.ApplicablePromotion> applicablePromotions = getAllActivePromotions().stream()
                .filter(promo -> {
                    boolean dateValid = isInValidDateRange(promo);
                    boolean minValueValid = promo.getMinimumOrderValue() == null
                            || grandTotal.compareTo(promo.getMinimumOrderValue()) >= 0;

                    if (!dateValid || !minValueValid) return false;

                    if (isMember) {
                        return isTierEligible(user, promo);
                    } else {
                        return promo.getRequiredLoyaltyTier() == null;
                    }
                })
                .map(promo -> BookingPreviewResponse.ApplicablePromotion.builder()
                        .promotionId(promo.getPromotionId())
                        .title(promo.getTitle())
                        .description(promo.getDescription())
                        .discountValue(promo.getDiscountValue())
                        .discountType(promo.getDiscountType())
                        .minimumOrderValue(promo.getMinimumOrderValue())
                        .startDate(
                                promo.getStartDate() != null
                                        ? promo.getStartDate().toString()
                                        : null)
                        .endDate(promo.getEndDate() != null ? promo.getEndDate().toString() : null)
                        .requiredLoyaltyTier(
                                promo.getRequiredLoyaltyTier() != null
                                        ? promo.getRequiredLoyaltyTier().getTierName()
                                        : null)
                        .build())
                .toList();

        Map<String, Object> responseData =
                Map.of("promotions", applicablePromotions, "total", applicablePromotions.size());

        return ResponseEntity.ok(new ResponseObject(200, "Applicable promotions fetched successfully", responseData));
    }


    private boolean isInValidDateRange(Promotion promo) {
        LocalDateTime now = LocalDateTime.now();
        return (promo.getStartDate() == null || !now.isBefore(promo.getStartDate()))
                && (promo.getEndDate() == null || !now.isAfter(promo.getEndDate()));
    }

    private boolean isTierEligible(User user, Promotion promo) {
        LoyaltyTier userTier = user.getCustomerLoyalty().getCurrentTier();
        LoyaltyTier requiredTier = promo.getRequiredLoyaltyTier();

        if (requiredTier == null) return true;

        return userTier != null && userTier.getRankLevel() >= requiredTier.getRankLevel();
    }

    private List<Promotion> getAllActivePromotions() {
        return promotionRepository.findByStatusTrue();
    }

    @Override
    @Transactional
    public void ExpiredBookings() {
        List<Booking> expiredPending =
                bookingRepository.findAllByStatusAndConfirmExpiryTimeBefore(BookingStatus.PENDING, LocalDateTime.now());
        expiredPending.forEach(this::cancelExpiredBooking);

        // Hủy booking CONFIRMED quá hạn thanh toán
        List<Booking> expiredConfirmed = bookingRepository.findAllByStatusAndPaymentExpiryTimeBefore(
                BookingStatus.CONFIRMED, LocalDateTime.now());
        expiredConfirmed.forEach(this::cancelExpiredBooking);

        if (!expiredPending.isEmpty() || !expiredConfirmed.isEmpty()) {
            // Fixed: Replace System.out.println with log
            if (log.isInfoEnabled()) {
                log.info("Đã hủy {} booking quá hạn.", expiredPending.size() + expiredConfirmed.size());
            }
        }
    }

    @Override
    @Transactional
    public void handleSuccessfulPayment(String bookingId) {
        try {
            Booking booking = bookingRepository
                    .findById(bookingId)
                    .orElseThrow(() -> new ResourceNotFoundException(BOOKING_NOT_FOUND));

            // Chỉ tự động gửi QR code cho booking online đã thanh toán thành công
            if (booking.getStatus() == BookingStatus.PAID && booking.getChannel() == BookingChannel.ONLINE) {

                // Tự động tạo và gửi QR code qua email
                generateAndEmailQRCode(bookingId);
                log.info("QR code automatically generated and sent for online booking: {}", bookingId);
            }
        } catch (Exception e) {
            log.error("Failed to handle successful payment for booking {}", bookingId, e);
            // Không throw exception để không ảnh hưởng đến flow thanh toán chính
        }
    }

    // Helper methods to avoid object instantiation in loops
    private Map<String, Object> createFoodItemMap(BookingFoodItem foodItem) {
        Map<String, Object> food = new HashMap<>();
        food.put(NAME_KEY, foodItem.getFoodItem().getName());
        food.put(QUANTITY_KEY, foodItem.getQuantity());
        return food;
    }

    private Map<String, Object> createFoodComboMap(BookingFoodCombo foodCombo) {
        Map<String, Object> food = new HashMap<>();
        String comboFoodNames = foodCombo.getCombo().getItems().stream()
                .map(itemCombo -> itemCombo.getFoodItem().getName())
                .distinct()
                .collect(Collectors.joining(", "));
        food.put(NAME_KEY, comboFoodNames);
        food.put(QUANTITY_KEY, foodCombo.getQuantity());
        return food;
    }

    @Override
    @Transactional
    @SuppressWarnings({"PMD.AvoidInstantiatingObjectsInLoops"})
    public ResponseObject createAIBooking(String email, com.group5.movietheater.dto.request.AIBookingRequest request) {
        // Get user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Validate showtime detail
        ShowtimeDetail showtimeDetail = showtimeDetailRepository.findById(request.getShowtimeDetailId())
                .orElseThrow(() -> new ResourceNotFoundException("Showtime detail not found"));

        // Validate seats exist and are available
        List<ShowTimeDetailSeat> seats = new ArrayList<>();
        for (Long seatId : request.getSeatIds()) {
            ShowTimeDetailSeat seat = showTimeDetailSeatRepository

                    .findByShowtimeDetailAndSeatId(showtimeDetail, seatId)
                    .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
            
            if (!seat.getSeatStatus().equals(SeatStatus.AVAILABLE)) {
                throw new BadRequestException("Seat is not available: " + seat.getSeat().getSeatNumber());
            }
            seats.add(seat);
        }

        // Cancel any existing pending bookings for user
        List<Booking> existingBookings = bookingRepository.findAllByUserEmailAndStatusIn(
                email, List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED));
        for (Booking existingBooking : existingBookings) {
            cancelBooking(existingBooking);
        }

        // Create new booking
        Booking booking = createNewBooking(user);
        booking.setChannel(BookingChannel.ONLINE);
        
        // Reserve seats and create tickets
        List<Ticket> tickets = new ArrayList<>();
        for (ShowTimeDetailSeat seatDetail : seats) {
            seatDetail.setSeatStatus(SeatStatus.BOOKED);
            showTimeDetailSeatRepository.save(seatDetail);
            
            Ticket ticket = new Ticket();
            ticket.setBooking(booking);
            ticket.setSeat(seatDetail.getSeat());
            ticket.setShowtimeDetail(showtimeDetail);
            ticket.setPrice(seatDetail.getPrice()); // Use the stored price from ShowTimeDetailSeat
            tickets.add(ticket);
        }
        booking.setTickets(tickets);

        // Update available seats count
        showtimeDetail.setAvailableSeats(showtimeDetail.getAvailableSeats() - seats.size());
        showtimeDetailRepository.save(showtimeDetail);

        // Calculate total price using the same logic as manual booking
        BigDecimal totalPrice = calculateBookingTotalPrice(booking);
        booking.setTotalPrice(totalPrice);

        // Save booking
        bookingRepository.save(booking);

        // Create AI booking response with detailed information
        com.group5.movietheater.dto.response.AIBookingResponse.BookingDetails bookingDetails = 
                com.group5.movietheater.dto.response.AIBookingResponse.BookingDetails.builder()
                .movieTitle(showtimeDetail.getShowtime().getMovie().getTitle())
                .cinemaRoom(showtimeDetail.getShowtime().getCinemaRoom().getRoomName())
                .showtime(showtimeDetail.getStartTime())
                .seats(seats.stream()
                    .map(seat -> com.group5.movietheater.dto.response.AIBookingResponse.SeatInfo.builder()
                        .seatNumber(seat.getSeat().getSeatNumber())
                        .seatType(seat.getSeat().getType().toString())
                        .price(seat.getPrice())
                        .build())
                    .collect(Collectors.toList()))
                .totalPrice(totalPrice)
                .confirmExpiryTime(booking.getConfirmExpiryTime())
                .build();

        com.group5.movietheater.dto.response.AIBookingResponse response = 
                com.group5.movietheater.dto.response.AIBookingResponse.builder()
                .bookingId(booking.getBookingId())
                .status("preview")
                .message("Booking được tạo thành công! Vui lòng xem lại thông tin và xác nhận.")
                .bookingDetails(bookingDetails)
                .build();

        return new ResponseObject(
                HttpStatus.CREATED.value(),
                "AI booking created successfully",
                response
        );
    }

    @Override
    public Map<String, Long> convertSeatNamesToIds(Long showtimeDetailId, List<String> seatNames) {
        // Validate showtime detail exists
        showtimeDetailRepository.findById(showtimeDetailId)
                .orElseThrow(() -> new ResourceNotFoundException("Showtime detail not found"));

        // Get all seats for this showtime
        List<ShowTimeDetailSeat> showtimeSeats = showTimeDetailSeatRepository
                .findByShowtimeDetailShowtimeDetailId(showtimeDetailId);

        // Create mapping from seat number to seat ID
        Map<String, Long> seatMapping = new HashMap<>();
        
        for (String seatName : seatNames) {
            boolean found = false;
            for (ShowTimeDetailSeat seatDetail : showtimeSeats) {
                if (seatDetail.getSeat().getSeatNumber().equals(seatName)) {
                    seatMapping.put(seatName, seatDetail.getSeat().getId());
                    found = true;
                    break;
                }
            }
            if (!found) {
                throw new ResourceNotFoundException("Seat not found: " + seatName);
            }
        }
        
        return seatMapping;
    }




}
