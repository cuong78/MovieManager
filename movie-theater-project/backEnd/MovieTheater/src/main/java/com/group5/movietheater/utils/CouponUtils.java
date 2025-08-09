package com.group5.movietheater.utils;

import java.util.UUID;

public class CouponUtils {
    public static String generateUniqueCode(int length) {
        return UUID.randomUUID()
                .toString()
                .replaceAll("-", "")
                .substring(0, length)
                .toUpperCase();
    }
}
