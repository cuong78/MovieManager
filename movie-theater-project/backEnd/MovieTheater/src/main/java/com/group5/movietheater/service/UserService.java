package com.group5.movietheater.service;

import java.util.List;

import com.group5.movietheater.dto.request.UserUpdateRequest;
import com.group5.movietheater.dto.response.MemberResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.UserInfoResponse;
import com.group5.movietheater.entity.User;

public interface UserService {
    List<MemberResponse> getAllUsers(int page, int size);

    MemberResponse getUserProfile(String username);

    MemberResponse updateUserProfile(String username, UserUpdateRequest request);

    User findByUsername(String username);

    ResponseObject getUserPageCount(int size);

    UserInfoResponse getUserInfoByPhoneNumber(String phoneNumber);

    String getUserNameById(Long userId);
}
