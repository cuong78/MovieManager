package com.group5.movietheater.service;

import java.math.BigDecimal;

import com.group5.movietheater.dto.request.VietQrCallbackRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface PaymentService {
    ResponseObject processCashPayment(String email, BigDecimal cashAmount);

    ResponseObject createVietQrPayment(String email);

    ResponseObject handleVietQrCallback(VietQrCallbackRequest callbackRequest);

    ResponseObject getPaymentStatus(String email);
}
