package com.group5.movietheater.service;

import java.time.LocalDateTime;
import java.util.List;

import com.group5.movietheater.dto.request.DashboardRequest;
import com.group5.movietheater.dto.request.RevenueRequest;
import com.group5.movietheater.dto.response.PromotionUsageStats;
import com.group5.movietheater.dto.response.ResponseObject;

public interface DashboardService {

    List<PromotionUsageStats> getPromotionUsageStats(LocalDateTime startDate, LocalDateTime endDate);

    ResponseObject getDashboardStats(RevenueRequest request);

    ResponseObject generateRevenueReport(RevenueRequest request);

    ResponseObject generateRevenueReportDateRange(DashboardRequest request);
}
