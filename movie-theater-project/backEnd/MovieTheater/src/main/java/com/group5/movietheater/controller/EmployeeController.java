package com.group5.movietheater.controller;

import java.util.Collections;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.EmployeeCreateRequest;
import com.group5.movietheater.dto.request.EmployeeUpdateRequest;
import com.group5.movietheater.dto.response.EmployeeResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.exception.exceptions.ForbiddenException;
import com.group5.movietheater.service.EmployeeService;
import com.group5.movietheater.service.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@SecurityRequirement(name = "api")
@EnableMethodSecurity
@RequiredArgsConstructor
public class EmployeeController {

    private final UserService userService;
    private final EmployeeService employeeService;
    private static final String EMPLOYEE_MANAGE = "hasAnyAuthority('COUPON_MANAGE')";

    @GetMapping("/getAll")
    @PreAuthorize(EMPLOYEE_MANAGE)
    public ResponseEntity<ResponseObject> getAllEmployees(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userService.findByUsername(username);

        List<EmployeeResponse> employees;

        // Check if ADMIN role exists
        boolean isAdmin =
                currentUser.getRoles().stream().anyMatch(role -> PredefinedRole.ADMIN_ROLE.equals(role.getName()));



        // Check if EMPLOYEE role exists
        boolean isEmployee =
                currentUser.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName()));

        if (isAdmin) {
            employees = employeeService.getAllEmployees(page, size);
        } else if (isEmployee) {
            EmployeeResponse empResponse = employeeService.convertToEmployeeResponse(currentUser);
            employees = Collections.singletonList(empResponse);
        } else {
            throw new ForbiddenException("Access denied");
        }

        String message = employees.isEmpty() ? "Empty list!" : "Get all employees successfully";
        return ResponseEntity.ok(new ResponseObject(200, message, employees));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(EMPLOYEE_MANAGE)
    public ResponseEntity<ResponseObject> deactivateEmployee(@PathVariable Long id) {
        EmployeeResponse employee = employeeService.deactivateEmployee(id);

        ResponseObject response = new ResponseObject(200, "Employee deactivated successfully", employee);
        return ResponseEntity.ok(response);
    }

    @PostMapping("")
    @PreAuthorize(EMPLOYEE_MANAGE)
    public ResponseEntity<ResponseObject> addEmployee(@Valid @RequestBody EmployeeCreateRequest request) {

        // Manually check password match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        EmployeeResponse newEmployee = employeeService.createEmployee(request);

        ResponseObject response = new ResponseObject(200, "Employee added successfully", newEmployee);
        return ResponseEntity.status(201).body(response);
    }

    // Get employee by ID for editing
    @GetMapping("/{id}")
    @PreAuthorize(EMPLOYEE_MANAGE)
    public ResponseEntity<ResponseObject> getEmployeeById(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userService.findByUsername(username);

        if (currentUser == null) {
            throw new ForbiddenException("Access denied");
        }

        boolean isEmployee =
                currentUser.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName()));

        if (isEmployee && !currentUser.getUserId().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ResponseObject(403, "Access denied: cannot view other employees' info", null));
        }

        EmployeeResponse employeeResponse = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(new ResponseObject(200, "Employee details retrieved successfully", employeeResponse));
    }

    @PutMapping("/{id}")
    @PreAuthorize(EMPLOYEE_MANAGE)
    public ResponseEntity<ResponseObject> updateEmployee(
            @PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User currentUser = userService.findByUsername(username);

        if (currentUser == null) {
            throw new ForbiddenException("Access denied");
        }

        boolean isEmployee =
                currentUser.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName()));

        if (isEmployee && !currentUser.getUserId().equals(id)) {
            throw new ForbiddenException("Access denied: You can only update your own profile");
        }

        if (request.getPassword() != null
                && !request.getPassword().isEmpty()
                && !request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        EmployeeResponse updatedEmployee = employeeService.updateEmployee(id, request, currentUser);
        return ResponseEntity.ok(new ResponseObject(200, "Employee updated successfully", updatedEmployee));
    }

    @GetMapping("/page-count")
    @PreAuthorize(EMPLOYEE_MANAGE)
    public ResponseEntity<ResponseObject> getEmployeePageCount(@RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(employeeService.getEmployeePageCount(size));
    }
}
