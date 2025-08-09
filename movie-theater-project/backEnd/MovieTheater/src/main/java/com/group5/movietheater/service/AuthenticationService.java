package com.group5.movietheater.service;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.group5.movietheater.dto.request.FacebookLoginRequest;
import com.group5.movietheater.dto.request.GoogleLoginRequest;
import com.group5.movietheater.dto.request.LoginRequest;
import com.group5.movietheater.dto.request.UserRegistrationRequest;
import com.group5.movietheater.dto.response.UserResponse;
import com.group5.movietheater.entity.User;

public interface AuthenticationService extends UserDetailsService {
    User register(UserRegistrationRequest request);

    UserResponse login(LoginRequest loginRequest);

    void createPasswordResetTokenForAccount(User user, String token);

    User validatePasswordResetToken(String token);

    void changePassword(User user, String newPassword);

    void deleteResetToken(String token);

    UserResponse authenticateWithGoogle(GoogleLoginRequest request);

    UserResponse authenticateWithOAuth2(String email, String name);

    void verifyAccount(String token);

    UserResponse authenticateWithFacebook(FacebookLoginRequest request);

    UserResponse getUserResponse(String email, String name);

    void deleteAllResetTokensByUser(User user);

    void resetPasswordWithToken(String token, String newPassword);

    void changeUserPassword(String oldPassword, String newPassword);
}
