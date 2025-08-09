package com.group5.movietheater.service;

import com.group5.movietheater.entity.Booking;

public interface LoyaltyPointService {
    void awardPointsForBooking(Booking booking);
}
