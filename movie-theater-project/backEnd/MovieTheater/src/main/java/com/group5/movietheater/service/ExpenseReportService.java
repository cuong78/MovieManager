package com.group5.movietheater.service;

import com.group5.movietheater.dto.request.ExpenseReportRequest;
import com.group5.movietheater.dto.response.ResponseObject;

/**
 * Service interface for expense reports
 */
public interface ExpenseReportService {

    ResponseObject generateExpenseReport(ExpenseReportRequest request);


}
