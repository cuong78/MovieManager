package com.group5.movietheater.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.MemberResponse;
import com.group5.movietheater.dto.response.UserInfoResponse;
import com.group5.movietheater.dto.response.UserResponse;
import com.group5.movietheater.entity.User;

@Component
public class UserMapper {
    public MemberResponse toUserResponse(User user) {
        return MemberResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .identity_Card(user.getIdentityCard())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .address(user.getAddress())
                .dateOfBirth(user.getDateOfBirth())
                .status(user.getStatus())
                .roles(user.getRoles().stream().map(role -> role.getName()).collect(Collectors.toSet()))
                .build();
    }

    public UserInfoResponse toUserInfoResponse(User user) {
        return new UserInfoResponse(user.getUserId(), user.getIdentityCard(), user.getFullName(), user.getPhone());
    }


    // Convert User -> UserResponse (cho login)
    public static UserResponse toResponse(User user, String token, String refreshToken) {
        return UserResponse.builder().token(token).refreshToken(refreshToken).build();
    }
}
