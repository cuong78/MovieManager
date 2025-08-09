package com.group5.movietheater.service;

import java.math.BigDecimal;
import java.util.Map;

import com.group5.movietheater.dto.response.ResponseObject;

public interface PaymentService {
    ResponseObject processCashPayment(String email, BigDecimal cashAmount);

    ResponseObject createVnPayUrl(String email);

    Map<String, String> handleVNPayReturn(Map<String, String> params);

    Map<String, String> handleVNPayIPN(Map<String, String> params);
}
