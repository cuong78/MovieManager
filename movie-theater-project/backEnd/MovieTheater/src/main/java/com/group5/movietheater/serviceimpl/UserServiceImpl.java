package com.group5.movietheater.serviceimpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.group5.movietheater.dto.request.UserUpdateRequest;
import com.group5.movietheater.dto.response.MemberResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.UserInfoResponse;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.entity.UserActivityLog;
import com.group5.movietheater.enums.ActivityType;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
import com.group5.movietheater.mapper.UserMapper;
import com.group5.movietheater.repository.UserActivityLogRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserActivityLogRepository userActivityLogRepository;

    // Fix: Add @Override annotation
    @Override
    public List<MemberResponse> getAllUsers(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size)).stream()
                .map(userMapper::toUserResponse)
                .toList();
    }

    // Fix: Add @Override annotation
    @Override
    public MemberResponse getUserProfile(String username) {
        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return userMapper.toUserResponse(user);
    }

    // Fix: Add @Override annotation
    @Override
    public UserInfoResponse getUserInfoByPhoneNumber(String phoneNumber) {
        User user = userRepository
                .findByPhone(phoneNumber)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone number: " + phoneNumber));
        return userMapper.toUserInfoResponse(user);
    }

    // Fix: Add @Override annotation
    @Override
    public MemberResponse updateUserProfile(String username, UserUpdateRequest request) {
        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        UserActivityLog log = null;
        try {
            if (!request.getEmail().equals(user.getEmail())
                    && userRepository.existsByEmailAndUserIdNot(request.getEmail(), user.getUserId())) {
                throw new ConflictException("Email already in use by another account");
            }

            if (!request.getPhone().equals(user.getPhone())
                    && userRepository.existsByPhoneAndUserIdNot(request.getPhone(), user.getUserId())) {
                throw new ConflictException("Phone number already in use by another account");
            }

            if (!request.getIdentityCard().equals(user.getIdentityCard())
                    && userRepository.existsByIdentityCardAndUserIdNot(request.getIdentityCard(), user.getUserId())) {
                throw new ConflictException("Identity card already in use by another account");
            }

            user.setFullName(request.getFullName());
            user.setDateOfBirth(request.getDateOfBirth());
            user.setGender(request.getGender());
            user.setEmail(request.getEmail());
            user.setIdentityCard(request.getIdentityCard());
            user.setPhone(request.getPhone());
            user.setAddress(request.getAddress());

            // Fix: Use StringUtils.hasText() instead of trim().isEmpty()
            if (StringUtils.hasText(request.getPassword())) {
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            }

            User updatedUser = userRepository.save(user);

            log = UserActivityLog.builder()
                    .activityType(ActivityType.PROFILE_UPDATE)
                    .userId(user.getUserId())
                    .editorId(user.getUserId())
                    .timestamp(LocalDateTime.now())
                    .status("SUCCESS")
                    .details("Updated fields: " + getUpdatedFields(request))
                    .build();

            return userMapper.toUserResponse(updatedUser);
        } catch (RuntimeException e) {
            log = UserActivityLog.builder()
                    .activityType(ActivityType.PROFILE_UPDATE)
                    .userId(user.getUserId())
                    .editorId(user.getUserId())
                    .timestamp(LocalDateTime.now())
                    .status("FAIL")
                    .details("Update failed: " + e.getMessage())
                    .build();

            throw e;
        } finally {
            if (log != null) {
                userActivityLogRepository.save(log);
            }
        }
    }

    private String getUpdatedFields(UserUpdateRequest request) {
        List<String> fields = new ArrayList<>();

        if (StringUtils.hasText(request.getFullName())) {
            fields.add("fullName");
        }
        if (StringUtils.hasText(request.getPassword())) {
            fields.add("password");
        }
        if (request.getDateOfBirth() != null) {
            fields.add("dateOfBirth");
        }
        if (request.getGender() != null) {
            fields.add("gender");
        }
        if (StringUtils.hasText(request.getEmail())) {
            fields.add("email");
        }
        if (StringUtils.hasText(request.getIdentityCard())) {
            fields.add("identityCard");
        }
        if (StringUtils.hasText(request.getPhone())) {
            fields.add("phone");
        }
        if (StringUtils.hasText(request.getAddress())) {
            fields.add("address");
        }

        return !fields.isEmpty() ? String.join(", ", fields) : "No fields updated";
    }

    // Fix: Add @Override annotation
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    // Fix: Add @Override annotation
    @Override
    public ResponseObject getUserPageCount(int size) {
        if (size <= 0) {
            return new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Size must be greater than 0", null);
        }

        long totalUsers = userRepository.count();
        int totalPages = (int) Math.ceil((double) totalUsers / size);

        return new ResponseObject(HttpStatus.OK.value(), "Total pages for users", totalPages);
    }

    @Override
    public String getUserNameById(Long userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User không tồn tại"))
                .getFullName();
    }
}