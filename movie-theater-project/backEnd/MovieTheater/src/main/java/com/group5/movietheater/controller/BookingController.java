package com.group5.movietheater.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.BookingRequest;
import com.group5.movietheater.dto.request.FoodOnlyBookingRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.service.BookingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/booking")
@SecurityRequirement(name = "api")
@Tag(name = "Booking Management", description = "APIs for managing bookings")
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @GetMapping("/my-bookings")
    @Operation(summary = "Lấy tất cả booking của người dùng theo username")
    public ResponseEntity<ResponseObject> getMyBookings() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal(); // Spring Security trả về User đã đăng nhập
        String username = user.getUsername(); // Lấy username

        return ResponseEntity.ok(bookingService.getMyBookingsByUsername(username));
    }

    @GetMapping(value = "/generate-qr/{bookingId}", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Generate QR code image for booking")
    public ResponseEntity<byte[]> generateQRCode(@PathVariable String bookingId) {
        try {
            byte[] qrImage = bookingService.generateQRCodeImage(bookingId);
            return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(qrImage);
        } catch (Exception e) {
            log.error("Failed to generate QR code", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/scan-qr")
    @Operation(summary = "Scan QR code for booking")
    public ResponseEntity<ResponseObject> scanQRCode(@RequestParam String bookingId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(bookingService.processQRScan(bookingId, user));
    }

    @GetMapping(value = "/latest-paid-qr", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Get latest paid booking QR code image")
    public ResponseEntity<byte[]> getLatestPaidBookingQRImage() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        try {
            // Lấy booking ID từ booking mới nhất
            ResponseObject bookingResponse = bookingService.getLatestPaidBooking(user.getEmail());
            if (bookingResponse.getStatusCode() != HttpStatus.OK.value()) {
                return ResponseEntity.notFound().build();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> bookingData = (Map<String, Object>) bookingResponse.getData();
            String bookingId = (String) bookingData.get("bookingId");

            // Kiểm tra trạng thái booking
            Booking booking = bookingService.getBookingById(bookingId);
            if (booking.getStatus() != BookingStatus.PAID) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            // Tạo và trả về QR code
            byte[] qrImage = bookingService.generateQRCodeImage(bookingId);
            return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(qrImage);
        } catch (Exception e) {
            log.error("Failed to generate latest booking QR code", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    @Operation(summary = "Create a new booking")
    public ResponseEntity<ResponseObject> createBooking(@RequestBody BookingRequest request) {
        // Lấy userId từ authentication context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();
        return ResponseEntity.ok(bookingService.createBooking(email, request));
    }

    @PostMapping("/food-only")
    @Operation(summary = "Create a food-only booking (no tickets)")
    public ResponseEntity<ResponseObject> createFoodOnlyBooking(
            @RequestBody FoodOnlyBookingRequest request, @RequestParam(required = false) String bookingId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();

        ResponseObject response = bookingService.createFoodOnlyBooking(email, request, bookingId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/preview")
    @Operation(summary = "Preview pending booking before confirm")
    public ResponseEntity<ResponseObject> previewBooking() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(bookingService.getPendingBooking(user));
    }

    @DeleteMapping("/cancel")
    @Operation(summary = "Cancel pending booking manually")
    public ResponseEntity<ResponseObject> cancelPendingBooking() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();
        return ResponseEntity.ok(bookingService.cancelPendingBooking(email));
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirm a pending booking and apply promotion or coupon")
    public ResponseEntity<ResponseObject> confirmBooking(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Long promotionId,
            @RequestParam(required = false) String couponCode,
            @RequestParam(required = false) Integer pointsToUse
            ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        String email = currentUser.getEmail();

        return ResponseEntity.ok(bookingService.confirmBooking(email, promotionId, couponCode, phone, pointsToUse));
    }

    @PostMapping("/getPriceBooking")
    @Operation(summary = "Confirm a pending booking and apply promotion or coupon")
    public ResponseEntity<ResponseObject> getPriceBooking(
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Long promotionId,
            @RequestParam(required = false) String couponCode,
            @RequestParam(required = false) Integer pointsToUse
            ) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        String email = currentUser.getEmail();

        return ResponseEntity.ok(
                bookingService.GetPriceBeforeConfirm(email, promotionId, couponCode, phone, pointsToUse));
    }

    @GetMapping("/latest-paid")
    @Operation(summary = "Get the latest paid booking of the current user")
    public ResponseEntity<ResponseObject> getLatestPaidBooking() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();

        ResponseObject response = bookingService.getLatestPaidBooking(email);
        return ResponseEntity.ok(response);
    }

    @SuppressWarnings("PMD.NullAssignment")
    @GetMapping("/applicable-promotions")
    public ResponseEntity<ResponseObject> getApplicablePromotions(
            Authentication authentication, @RequestParam(value = "userId", required = false) Long userId) {
        User userToUse;
        User employee;

        if (userId != null) {
            userToUse = userRepository
                    .findById(userId)
                    .orElseThrow(() -> new NotFoundException("User with ID " + userId + " not found"));
            employee = (User) authentication.getPrincipal();
        } else {
            userToUse = (User) authentication.getPrincipal();
            employee = null;
        }

        return bookingService.getApplicablePromotionsForPendingBooking(userToUse, employee);
    }

    @PostMapping("/convert-seat-names")
    @Operation(summary = "Convert seat names to seat IDs for a specific showtime")
    public ResponseEntity<ResponseObject> convertSeatNamesToIds(
            @RequestBody Map<String, Object> request) {
        try {
            Long showtimeDetailId = Long.valueOf(request.get("showtimeDetailId").toString());
            @SuppressWarnings("unchecked")
            List<String> seatNames = (List<String>) request.get("seatNames");
            
            Map<String, Long> seatMapping = bookingService.convertSeatNamesToIds(showtimeDetailId, seatNames);
            
            return ResponseEntity.ok(new ResponseObject(
                HttpStatus.OK.value(), 
                "Seat names converted successfully", 
                seatMapping
            ));
        } catch (Exception e) {
            log.error("Failed to convert seat names to IDs", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Error: " + e.getMessage(), null));
        }
    }

    @PostMapping("/ai-booking")
    @Operation(summary = "Create a booking through AI chat")
    public ResponseEntity<ResponseObject> createAIBooking(@RequestBody com.group5.movietheater.dto.request.AIBookingRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        String email = user.getEmail();

        return ResponseEntity.ok(bookingService.createAIBooking(email, request));
    }



    @PostMapping("/cleanup-expired")
    @Operation(summary = "Cleanup expired bookings")
    public ResponseEntity<ResponseObject> cleanupExpiredBookings() {
        try {
            bookingService.ExpiredBookings();
            return ResponseEntity.ok(
                    new ResponseObject(HttpStatus.OK.value(), "Expired bookings cleanup completed successfully", null));
        } catch (Exception e) {
            return ResponseEntity.ok(new ResponseObject(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    "Error occurred during cleanup: " + e.getMessage(),
                    null));
        }
    }

    // API public: Lấy thông tin booking theo bookingId (không cần đăng nhập)
    @GetMapping("/public/{bookingId}")
    @Operation(summary = "Get booking info by bookingId (public, no authentication)")
    public ResponseEntity<ResponseObject> getBookingPublic(@PathVariable String bookingId) {
        try {
            Booking booking = bookingService.getBookingById(bookingId);
            if (booking == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ResponseObject(HttpStatus.NOT_FOUND.value(), "Booking not found", null));
            }
            // Custom response for frontend
            Map<String, Object> data = new HashMap<>();
            data.put("bookingId", booking.getBookingId());
            data.put("status", booking.getStatus());
            data.put("createdAt", booking.getBookingDate());
            List<Map<String, Object>> tickets = booking.getTickets().stream().map(ticket -> {
                Map<String, Object> t = new HashMap<>();
                t.put("seatName", ticket.getSeat().getSeatNumber());
                t.put("roomName", ticket.getShowtimeDetail().getShowtime().getCinemaRoom().getRoomName());
                t.put("showtime", ticket.getShowtimeDetail().getStartTime());
                // Add more fields if needed
                return t;
            }).toList();
            data.put("tickets", tickets);
            return ResponseEntity.ok(new ResponseObject(HttpStatus.OK.value(), "Success", data));
        } catch (Exception e) {
            log.error("Failed to get booking public info", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseObject(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error", null));
        }
    }
}
