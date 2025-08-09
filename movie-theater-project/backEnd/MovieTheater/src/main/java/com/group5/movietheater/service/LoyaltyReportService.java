package com.group5.movietheater.service;

import java.io.IOException;

import org.springframework.http.ResponseEntity;

import com.group5.movietheater.dto.request.LoyaltyReportRequest;
import com.group5.movietheater.dto.response.LoyaltyReportResponse;
import com.group5.movietheater.dto.response.ResponseObject;

public interface LoyaltyReportService {
    ResponseEntity<ResponseObject> generateReportResponse(Long loyaltyId, LoyaltyReportRequest request);

    LoyaltyReportResponse generateReport(Long loyaltyId, LoyaltyReportRequest request) throws Exception;

}
