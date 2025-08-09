package com.group5.movietheater.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import com.group5.movietheater.enums.BookingChannel;
import com.group5.movietheater.enums.BookingStatus;

import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Booking {
    @Id
    private String bookingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;

    @ManyToOne
    private Coupon coupon;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime bookingDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<Ticket> tickets = new ArrayList<>();

    @Column
    private LocalDateTime confirmExpiryTime; // Thời hạn confirm

    @Column
    private LocalDateTime paymentExpiryTime; // Thời hạn thanh toán

    @Column(name = "created_by") // Người tạo booking (employee hoặc chính member)
    private Long createdBy;

    @Column(name = "confirmed_by") // Người xác nhận booking (employee hoặc chính member)
    private Long confirmedBy;

    @Column(name = "customer_id") // Người thụ hưởng (luôn là member)
    private Long customerId;

    @Column
    private String CustomerPhone;

    @Column(name = "points_used")
    private Integer pointsUsed = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_channel")
    private BookingChannel channel; // ONLINE hoặc OFFLINE

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<BookingFoodItem> foodItems = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<BookingFoodCombo> foodCombos = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showtime_detail_id", nullable = true)
    private ShowtimeDetail showtimeDetail;

    @PrePersist
    public void setExpiryTimes() {
        LocalDateTime now = LocalDateTime.now();
        if (bookingDate == null) {
            bookingDate = now;
        }
        this.confirmExpiryTime = now.plusMinutes(2);
        this.paymentExpiryTime = null;
    }
}
