package com.group5.movietheater.service;

import java.util.List;

import com.group5.movietheater.dto.request.EmployeeCreateRequest;
import com.group5.movietheater.dto.request.EmployeeUpdateRequest;
import com.group5.movietheater.dto.response.EmployeeResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.User;

public interface EmployeeService {
    List<EmployeeResponse> getAllEmployees(int page, int size);

    EmployeeResponse deactivateEmployee(Long id);

    EmployeeResponse createEmployee(EmployeeCreateRequest request);

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request, User currentUser);

    ResponseObject getEmployeePageCount(int size);

    EmployeeResponse convertToEmployeeResponse(User user);
}
