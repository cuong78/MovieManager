package com.group5.movietheater.service;

import com.group5.movietheater.dto.request.AnalyticsRequest;
import com.group5.movietheater.dto.request.CustomerOrderPatternRequest;
import com.group5.movietheater.dto.request.ProductPerformanceRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface AnalyticsService {
    ResponseObject generateAnalytics(AnalyticsRequest request);


    ResponseObject generateCustomerOrderPatternReport(CustomerOrderPatternRequest request);

    ResponseObject generateProductPerformanceReport(ProductPerformanceRequest request);


}
