package com.group5.movietheater.service;

import com.group5.movietheater.dto.request.CustomDateRangeFinancialSummaryRequest;
import com.group5.movietheater.dto.request.FinancialSummaryRequest;
import com.group5.movietheater.dto.request.MonthlyFinancialSummaryRequest;
import com.group5.movietheater.dto.request.QuarterlyFinancialSummaryRequest;
import com.group5.movietheater.dto.response.ResponseObject;

/**
 * Service interface for financial summary
 */
public interface FinancialSummaryService {

    // monthly financial summary
    ResponseObject generateMonthlyFinancialSummary(MonthlyFinancialSummaryRequest request);


    // quarterly financial summary
    ResponseObject generateQuarterlyFinancialSummary(QuarterlyFinancialSummaryRequest request);


    // custom date range financial summary
    ResponseObject generateCustomDateRangeFinancialSummary(CustomDateRangeFinancialSummaryRequest request);

}
