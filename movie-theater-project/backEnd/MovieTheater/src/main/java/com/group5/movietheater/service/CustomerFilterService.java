package com.group5.movietheater.service;


import org.springframework.core.io.Resource;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;

import com.group5.movietheater.dto.request.CustomerFilterRequest;
import com.group5.movietheater.dto.response.CustomerDetailedResponse;

public interface CustomerFilterService {

    Page<CustomerDetailedResponse> filterCustomers(CustomerFilterRequest request);

    ResponseEntity<Resource> exportCustomersToCSV(CustomerFilterRequest request);

    String escapeCsv(String input);
}
