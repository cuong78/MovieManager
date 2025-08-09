package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.CustomerLoyalty;
import com.group5.movietheater.entity.PointHistory;
import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.enums.BookingStatus;
import com.group5.movietheater.repository.CustomerLoyaltyRepository;
import com.group5.movietheater.repository.PointHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoyaltyPointServiceImplTest {
    @Mock
    private CustomerLoyaltyRepository customerLoyaltyRepository;
    @Mock
    private PointHistoryRepository pointHistoryRepository;
    @InjectMocks
    private LoyaltyPointServiceImpl loyaltyPointService;

    private User memberUser;
    private Role memberRole;
    private Booking booking;

    @BeforeEach
    void setUp() {
        memberRole = new Role();
        memberRole.setName("MEMBER");
        memberUser = new User();
        memberUser.setUserId(1L);
        memberUser.setRoles(Set.of(memberRole));
        booking = new Booking();
        booking.setUser(memberUser);
        booking.setStatus(BookingStatus.PAID);
        booking.setTotalPrice(BigDecimal.valueOf(200_000));
    }

    @Test
    void awardPointsForBooking_NullBooking() {
        assertThrows(NullPointerException.class, () -> loyaltyPointService.awardPointsForBooking(null));
    }

    @Test
    void awardPointsForBooking_NotPaidStatus() {
        booking.setStatus(BookingStatus.PENDING);
        loyaltyPointService.awardPointsForBooking(booking);
        verifyNoInteractions(customerLoyaltyRepository, pointHistoryRepository);
    }

    @Test
    void awardPointsForBooking_UserNotMember() {
        User user = new User();
        user.setUserId(2L);
        user.setRoles(Set.of());
        booking.setUser(user);
        loyaltyPointService.awardPointsForBooking(booking);
        verifyNoInteractions(customerLoyaltyRepository, pointHistoryRepository);
    }

    @Test
    void awardPointsForBooking_UserIsMember_HasLoyalty() {
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setUser(memberUser);
        loyalty.setLoyaltyPoints(10);
        loyalty.setCurrentPoints(10);
        when(customerLoyaltyRepository.findByUserUserId(1L)).thenReturn(Optional.of(loyalty));
        when(customerLoyaltyRepository.save(any())).thenReturn(loyalty);
        loyaltyPointService.awardPointsForBooking(booking);
        assertEquals(30, loyalty.getLoyaltyPoints());
        assertEquals(30, loyalty.getCurrentPoints());
        verify(customerLoyaltyRepository).save(loyalty);
        verify(pointHistoryRepository).save(any(PointHistory.class));
    }

    @Test
    void awardPointsForBooking_UserIsMember_NoLoyalty() {
        when(customerLoyaltyRepository.findByUserUserId(1L)).thenReturn(Optional.empty());
        when(customerLoyaltyRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        loyaltyPointService.awardPointsForBooking(booking);
        verify(customerLoyaltyRepository, times(2)).save(any(CustomerLoyalty.class));
        verify(pointHistoryRepository).save(any(PointHistory.class));
    }

    @Test
    void awardPointsForBooking_CalculatePoints_RoundDown() {
        booking.setTotalPrice(BigDecimal.valueOf(25_000)); // 2 points
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setUser(memberUser);
        loyalty.setLoyaltyPoints(0);
        loyalty.setCurrentPoints(0);
        when(customerLoyaltyRepository.findByUserUserId(1L)).thenReturn(Optional.of(loyalty));
        when(customerLoyaltyRepository.save(any())).thenReturn(loyalty);
        loyaltyPointService.awardPointsForBooking(booking);
        assertEquals(2, loyalty.getLoyaltyPoints());
        assertEquals(2, loyalty.getCurrentPoints());
    }

    @Test
    void awardPointsForBooking_NullUser() {
        booking.setUser(null);
        assertThrows(NullPointerException.class, () -> loyaltyPointService.awardPointsForBooking(booking));
    }

    @Test
    void awardPointsForBooking_NullTotalPrice() {
        booking.setTotalPrice(null);
        assertThrows(NullPointerException.class, () -> loyaltyPointService.awardPointsForBooking(booking));
    }

    @Test
    void awardPointsForBooking_NullStatus() {
        booking.setStatus(null);
        assertDoesNotThrow(() -> loyaltyPointService.awardPointsForBooking(booking));
        verifyNoInteractions(customerLoyaltyRepository, pointHistoryRepository);
    }

    @Test
    void awardPointsForBooking_NullUserRoles() {
        memberUser.setRoles(null);
        assertThrows(NullPointerException.class, () -> loyaltyPointService.awardPointsForBooking(booking));
    }

    @Test
    void awardPointsForBooking_NullUserId() {
        memberUser.setUserId(null);
        assertThrows(NullPointerException.class, () -> loyaltyPointService.awardPointsForBooking(booking));
    }

    @Test
    void awardPointsForBooking_NullGetTotalPrice() {
        Booking booking = mock(Booking.class);
        when(booking.getStatus()).thenReturn(BookingStatus.PAID);
        when(booking.getUser()).thenReturn(memberUser);
        when(booking.getTotalPrice()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> loyaltyPointService.awardPointsForBooking(booking));
    }
}
