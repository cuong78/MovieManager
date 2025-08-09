package com.group5.movietheater.dto.internal;

import com.group5.movietheater.entity.User;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookingCustomerInfo {
    private User customer;
    private boolean isMember;
    private String customerPhone;
}
