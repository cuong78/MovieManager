package com.group5.movietheater.service;

import org.springframework.http.ResponseEntity;

import com.group5.movietheater.dto.request.BookingRequest;
import com.group5.movietheater.dto.request.FoodOnlyBookingRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface BookingService {
    ResponseObject createBooking(String email, BookingRequest request);

    ResponseObject getPendingBooking(User user);

    ResponseObject cancelPendingBooking(String email);
    // Updated signature: removed bookingId
    ResponseObject confirmBooking(
            String email,
            Long promotionId,
            String couponCode,
            String phone,
            Integer pointsToUse); // Updated signature: removed bookingId

    ResponseObject createFoodOnlyBooking(String email, FoodOnlyBookingRequest request, String bookingId);

    ResponseObject getMyBookingsByUsername(String username);

    ResponseObject getLatestPaidBooking(String email);

    ResponseEntity<ResponseObject> getApplicablePromotionsForPendingBooking(User user, User employee);


    void ExpiredBookings();

    ResponseObject GetPriceBeforeConfirm(
            String email, Long promotionId, String couponCode, String phone, Integer pointsToUse);

    ResponseObject processQRScan(String bookingId, User user);

    ResponseObject generateAndEmailQRCode(String bookingId);

    // Method to automatically generate and send QR code after successful payment
    void handleSuccessfulPayment(String bookingId);

    byte[] generateQRCodeImage(String bookingId) throws Exception;

    Booking getBookingById(String bookingId);

    // AI booking method for chat integration
    ResponseObject createAIBooking(String email, com.group5.movietheater.dto.request.AIBookingRequest request);
    
    // Convert seat names to seat IDs for AI booking
    Map<String, Long> convertSeatNamesToIds(Long showtimeDetailId, List<String> seatNames);
}
