package com.group5.movietheater.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.response.BookingPreviewResponse;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.enums.SeatStatus;
import com.group5.movietheater.repository.ShowTimeDetailSeatRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BookingMapper {

    private final ShowTimeDetailSeatRepository showTimeDetailSeatRepository;

    public BookingPreviewResponse toPreviewResponse(Booking booking, User authUser) {
        if (booking.getShowtimeDetail() == null && booking.getTickets().isEmpty()) {
            boolean isEmployee =
                    authUser.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName()));
            if (isEmployee) {
                List<BookingPreviewResponse.FoodItemPreview> foodItemPreviews = booking.getFoodItems().stream()
                        .map(bfi -> {
                            FoodItem item = bfi.getFoodItem();
                            BigDecimal totalPrice = item.getPrice().multiply(BigDecimal.valueOf(bfi.getQuantity()));
                            return BookingPreviewResponse.FoodItemPreview.builder()
                                    .id(item.getFoodItemId())
                                    .name(item.getName())
                                    .quantity(bfi.getQuantity())
                                    .unitPrice(item.getPrice())
                                    .totalPrice(totalPrice)
                                    .build();
                        })
                        .toList();
                List<BookingPreviewResponse.FoodComboPreview> comboPreviews = booking.getFoodCombos().stream()
                        .map(bfc -> {
                            FoodCombo combo = bfc.getCombo();
                            BigDecimal totalPrice = combo.getPrice().multiply(BigDecimal.valueOf(bfc.getQuantity()));
                            return BookingPreviewResponse.FoodComboPreview.builder()
                                    .id(combo.getFoodComboId())
                                    .name(combo.getName())
                                    .description(combo.getDescription())
                                    .quantity(bfc.getQuantity())
                                    .unitPrice(combo.getPrice())
                                    .totalPrice(totalPrice)
                                    .build();
                        })
                        .toList();
                return BookingPreviewResponse.builder()
                        .bookingId(booking.getBookingId())
                        .foodItems(foodItemPreviews)
                        .foodCombos(comboPreviews)
                        .totalPrice(booking.getTotalPrice())
                        .build();
            }
            throw new IllegalArgumentException("Booking has no showtime information");
        }

        // Get showtime info - either from tickets (if paid) or directly from booking (if pending)
        ShowtimeDetail showtimeDetail = !booking.getTickets().isEmpty()
                ? booking.getTickets().get(0).getShowtimeDetail()
                : booking.getShowtimeDetail();

        var showtime = showtimeDetail.getShowtime();

        String movieName = showtime.getMovie().getTitle();
        String screen = showtime.getCinemaRoom().getRoomName();
        String date = showtimeDetail.getStartTime().toLocalDate().toString();
        String time = showtimeDetail.getStartTime().toLocalTime().toString(); // HH:mm:ss

        // Get seats - either from tickets (if paid) or from booking's seatIds (if pending)
        List<BookingPreviewResponse.Seats> seats;
        if (!booking.getTickets().isEmpty()) {
            // Paid booking - seats are in tickets
            seats = booking.getTickets().stream()
                    .map(ticket -> new BookingPreviewResponse.Seats(
                            ticket.getSeat().getId().toString(),
                            ticket.getSeat().getSeatNumber(),
                            ticket.getSeat().getType(),
                            ticket.getPrice()))
                    .toList();
        } else {
            // Pending booking - get seats from ShowTimeDetailSeat
            seats =
                    showTimeDetailSeatRepository
                            .findByShowtimeDetailAndSeatStatus(showtimeDetail, SeatStatus.BOOKING)
                            .stream()
                            .map(detailSeat -> new BookingPreviewResponse.Seats(
                                    detailSeat.getSeat().getId().toString(),
                                    detailSeat.getSeat().getSeatNumber(),
                                    detailSeat.getSeat().getType(),
                                    detailSeat.getPrice()))
                            .toList();
        }

        List<BookingPreviewResponse.FoodItemPreview> foodItemPreviews = booking.getFoodItems().stream()
                .map(bfi -> {
                    FoodItem item = bfi.getFoodItem();
                    BigDecimal totalPrice = item.getPrice().multiply(BigDecimal.valueOf(bfi.getQuantity()));
                    return BookingPreviewResponse.FoodItemPreview.builder()
                            .id(item.getFoodItemId())
                            .name(item.getName())
                            .quantity(bfi.getQuantity())
                            .unitPrice(item.getPrice())
                            .totalPrice(totalPrice)
                            .build();
                })
                .toList();

        List<BookingPreviewResponse.FoodComboPreview> comboPreviews = booking.getFoodCombos().stream()
                .map(bfc -> {
                    FoodCombo combo = bfc.getCombo();
                    BigDecimal totalPrice = combo.getPrice().multiply(BigDecimal.valueOf(bfc.getQuantity()));
                    return BookingPreviewResponse.FoodComboPreview.builder()
                            .id(combo.getFoodComboId())
                            .name(combo.getName())
                            .description(combo.getDescription())
                            .quantity(bfc.getQuantity())
                            .unitPrice(combo.getPrice())
                            .totalPrice(totalPrice)
                            .build();
                })
                .toList();

        return BookingPreviewResponse.builder()
                .bookingId(booking.getBookingId())
                .movieName(movieName)
                .screen(screen)
                .date(date)
                .time(time)
                .seats(seats)
                .foodItems(foodItemPreviews)
                .foodCombos(comboPreviews)
                .totalPrice(booking.getTotalPrice())
                .build();
    }
}
