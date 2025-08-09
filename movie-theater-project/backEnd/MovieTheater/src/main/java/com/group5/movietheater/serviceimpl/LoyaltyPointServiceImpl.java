package com.group5.movietheater.serviceimpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.PointHistory;
import com.group5.movietheater.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.enums.PointHistoryType;
import com.group5.movietheater.repository.CustomerLoyaltyRepository;
import com.group5.movietheater.repository.PointHistoryRepository;
import com.group5.movietheater.service.LoyaltyPointService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoyaltyPointServiceImpl implements LoyaltyPointService {

    private final CustomerLoyaltyRepository customerLoyaltyRepository;
    private final PointHistoryRepository pointHistoryRepository;

    private static final BigDecimal POINTS_PER_VND = BigDecimal.valueOf(10000); // 10.000 VND = 1 điểm

    @Override
    @Transactional
    public void awardPointsForBooking(Booking booking) {
        if (!isEligibleForPoints(booking)) {
            return;
        }

        // Chỉ tích điểm nếu user của booking là MEMBER
        if (!isMember(booking.getUser())) {
            return;
        }

        // Phần còn lại giữ nguyên
        int pointsEarned = calculatePoints(booking.getTotalPrice());
        CustomerLoyalty loyalty = getOrCreateCustomerLoyalty(booking.getUser());
        loyalty.setLoyaltyPoints(loyalty.getLoyaltyPoints() + pointsEarned);
        loyalty.setCurrentPoints(loyalty.getCurrentPoints() + pointsEarned);
        customerLoyaltyRepository.save(loyalty);

        createPointHistory(booking.getUser(), booking, pointsEarned);
    }

    private boolean isEligibleForPoints(Booking booking) {
        // Chỉ tích điểm cho các booking đã thanh toán thành công
        return booking.getStatus() == BookingStatus.PAID;
    }

//    private User getUserToAwardPoints(Booking booking) {
//        // Trường hợp 1: User là member (tự đặt vé)
//        if (isMember(booking.getUser())) {
//            return booking.getUser();
//        }
//
//        // Trường hợp 2: Employee bán vé cho khách hàng đã đăng ký
//        // (Logic này giả định rằng trong quá trình confirmBooking,
//        // nếu nhập số điện thoại khách hàng thì user của booking đã được cập nhật)
//        return booking.getUser();
//    }

    private boolean isMember(User user) {
        return user.getRoles().stream().anyMatch(role -> "MEMBER".equals(role.getName()));
    }

    private int calculatePoints(BigDecimal totalPrice) {
        // Tính số điểm: totalPrice / 10.000 (làm tròn xuống)
        return totalPrice.divide(POINTS_PER_VND, 0, BigDecimal.ROUND_DOWN).intValue();
    }

    private CustomerLoyalty getOrCreateCustomerLoyalty(User user) {
        return customerLoyaltyRepository.findByUserUserId(user.getUserId()).orElseGet(() -> {
            CustomerLoyalty newLoyalty = new CustomerLoyalty();
            newLoyalty.setUser(user);
            newLoyalty.setLoyaltyPoints(0);
            newLoyalty.setCurrentPoints(0);
            return customerLoyaltyRepository.save(newLoyalty);
        });
    }

    private void createPointHistory(User user, Booking booking, int points) {
        PointHistory history = new PointHistory();
        history.setUser(user);
        history.setBooking(booking);
        history.setType(PointHistoryType.EARNED.name());
        history.setAmount(points);
        history.setDateTime(LocalDateTime.now());
        pointHistoryRepository.save(history);
    }
}
