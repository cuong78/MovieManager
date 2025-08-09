package com.group5.movietheater.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.group5.movietheater.dto.response.CustomerDetailedResponse;
import com.group5.movietheater.dto.response.MemberResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.UserInfoResponse;
import jakarta.validation.Valid;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.CustomerFilterRequest;
import com.group5.movietheater.dto.request.UserUpdateRequest;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.service.CustomerFilterService;
import com.group5.movietheater.service.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final CustomerFilterService customerFilterService;

    @GetMapping("/getByPhone")
    public ResponseEntity<ResponseObject> getUserInfoByPhone(@RequestParam(defaultValue = "0") String phone) {
        UserInfoResponse userInfo = userService.getUserInfoByPhoneNumber(phone);
        ResponseObject response = new ResponseObject(200, "Get users information successfully", userInfo);
        return ResponseEntity.ok(response);
    }


    @GetMapping
    @PreAuthorize("hasAnyAuthority('USER_MANAGE')")
    public ResponseEntity<ResponseObject> getAllUsers(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        List<MemberResponse> users = userService.getAllUsers(page, size);

        String message = users.isEmpty() ? "Empty list!" : "Get all users successfully";

        ResponseObject response = new ResponseObject(200, message, users);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<ResponseObject> getCurrentUserProfile(Authentication authentication) {
        String username = authentication.getName();
        MemberResponse userProfile = userService.getUserProfile(username);

        ResponseObject response = new ResponseObject(200, "Get profile successfully", userProfile);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    @PreAuthorize("hasAnyAuthority('USER_MANAGE')")
    public ResponseEntity<ResponseObject> updateProfile(
            @Valid @RequestBody UserUpdateRequest request, Authentication authentication) {

        try {
            String username = authentication.getName();
            MemberResponse updatedUser = userService.updateUserProfile(username, request);

            return ResponseEntity.ok()
                    .body(new ResponseObject(HttpStatus.OK.value(), "Profile updated successfully", updatedUser));
        } catch (ConflictException e) {
            throw e;
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException(e.getMessage(), e);
        } catch (RuntimeException e) {
            throw new BadRequestException(e.getMessage(), e);
        }
    }

    @GetMapping("/page-count")
    @PreAuthorize("hasAnyAuthority('USER_MANAGE')")
    public ResponseEntity<ResponseObject> getUserPageCount(@RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.getUserPageCount(size));
    }

    @PostMapping("/filter")
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    public ResponseEntity<ResponseObject> filterCustomers(@RequestBody CustomerFilterRequest request) {
        Page<CustomerDetailedResponse> pageResult = customerFilterService.filterCustomers(request);

        Map<String, Object> response = new HashMap<>();
        response.put("content", pageResult.getContent());
        response.put("currentPage", pageResult.getNumber());
        response.put("totalItems", pageResult.getTotalElements());
        response.put("totalPages", pageResult.getTotalPages());

        return ResponseEntity.ok(new ResponseObject(200, "Filtered customers retrieved successfully", response));
    }

    @PostMapping("/filter/export")
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    public ResponseEntity<Resource> exportCustomersToCSV(@RequestBody CustomerFilterRequest request) {
        return customerFilterService.exportCustomersToCSV(request);
    }

    @GetMapping("/{userId}/username")
    public ResponseEntity<ResponseObject> getUserNameById(@PathVariable Long userId) {
        String userName = userService.getUserNameById(userId);
        return ResponseEntity.ok(new ResponseObject(200, "Lấy tên người dùng thành công", userName));
    }
}
