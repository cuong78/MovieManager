package com.group5.movietheater.controller;

import java.util.UUID;
import com.group5.movietheater.dto.request.ChangePasswordRequest;
import com.group5.movietheater.dto.request.FacebookLoginRequest;
import com.group5.movietheater.dto.request.GoogleLoginRequest;
import com.group5.movietheater.dto.request.ResetPasswordWithTokenRequest;
import com.group5.movietheater.dto.request.ForgotPasswordRequest;
import com.group5.movietheater.dto.request.LoginRequest;
import com.group5.movietheater.dto.request.TokenRefreshRequest;
import com.group5.movietheater.dto.request.UserRegistrationRequest;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.UnauthorizedException;
import com.group5.movietheater.exception.exceptions.InternalServerErrorException;
import com.group5.movietheater.exception.exceptions.TokenRefreshException;
import com.group5.movietheater.exception.exceptions.ForbiddenException;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.IllegalArgumentException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.TokenRefreshResponse;
import com.group5.movietheater.dto.response.UserResponse;
import com.group5.movietheater.entity.RefreshToken;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.mapper.UserMapper;
import com.group5.movietheater.repository.RefreshTokenRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.repository.VerificationTokenRepository;
import com.group5.movietheater.service.AuthenticationService;
import com.group5.movietheater.service.EmailService;
import com.group5.movietheater.service.RefreshTokenService;
import com.group5.movietheater.service.TokenService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api")
@RequiredArgsConstructor
public class AuthenticationController {

    // Constants to avoid duplicate literals
    private static final String ACCOUNT_LOCKED_MESSAGE = "Account has been locked!";
    private static final String LOGIN_SUCCESSFUL = "Login successful";
    private static final String GOOGLE_LOGIN_SUCCESSFUL = "Google login successful";
    private static final String FACEBOOK_LOGIN_SUCCESSFUL = "Facebook login successful";
    private static final String OAUTH2_LOGIN_SUCCESSFUL = "OAuth2 login successful";

    private final AuthenticationService authenticationService;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserMapper userMapper;
    private final VerificationTokenRepository verificationTokenRepository;

    @Value("${frontend.url.base}")
    private String frontendUrl;

    @PostMapping("/register")
    public ResponseEntity<ResponseObject> register(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            User user = authenticationService.register(request);
            return ResponseEntity.ok()
                    .body(new ResponseObject(
                            HttpStatus.OK.value(),
                            "Registration successful, please check email for authentication",
                            userMapper.toUserResponse(user)));
        } catch (ConflictException e) {
            throw e;
        } catch (RuntimeException e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException(e.getMessage(), e);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseObject> login(@RequestBody LoginRequest loginRequest) {
        try {
            UserResponse userResponse = authenticationService.login(loginRequest);
            return ResponseEntity.ok()
                    .body(new ResponseObject(HttpStatus.OK.value(), LOGIN_SUCCESSFUL, userResponse));
        } catch (RuntimeException e) {
            // Fixed: Position literals first in String comparisons
            if (ACCOUNT_LOCKED_MESSAGE.equals(e.getMessage())) {
                // Fixed: Preserve stack trace
                throw new ForbiddenException(e.getMessage(), e);
            }
            // Fixed: Preserve stack trace
            throw new BadRequestException(e.getMessage(), e);
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ResponseObject> refreshToken(@Valid @RequestBody TokenRefreshRequest request) {
        try {
            String requestRefreshToken = request.getRefreshToken();
            return refreshTokenService
                    .findByToken(requestRefreshToken)
                    .map(refreshTokenService::verifyExpiration)
                    .map(RefreshToken::getUser)
                    .map(user -> {
                        String token = tokenService.generateToken(user);
                        return ResponseEntity.ok()
                                .body(new ResponseObject(
                                        HttpStatus.OK.value(),
                                        "Token refreshed successfully",
                                        new TokenRefreshResponse(token, requestRefreshToken)));
                    })
                    .orElseThrow(
                            () -> new TokenRefreshException(requestRefreshToken, "Refresh token is not in database!"));
        } catch (TokenRefreshException e) {
            // Fixed: Preserve stack trace
            throw new ForbiddenException(e.getMessage(), e);
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ResponseObject> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            User user = userRepository
                    .findByEmail(request.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("Email không tồn tại"));

            // Tạo token reset password
            String token = UUID.randomUUID().toString();

            // Xóa tất cả token cũ của user
            authenticationService.deleteAllResetTokensByUser(user);

            // Tạo token mới
            authenticationService.createPasswordResetTokenForAccount(user, token);

            // Tạo link reset password
            String resetPasswordLink = frontendUrl + "reset-password?token=" + token;

            String emailSubject = "Yêu cầu đặt lại mật khẩu";
            String emailText = "Vui lòng nhấp vào liên kết sau để đặt lại mật khẩu của bạn:\n\n"
                    + resetPasswordLink + "\n\n"
                    + "Liên kết này sẽ hết hạn sau 1 giờ.\n"
                    + "Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.";

            emailService.sendEmail(request.getEmail(), emailSubject, emailText);

            return ResponseEntity.ok()
                    .body(new ResponseObject(
                            HttpStatus.OK.value(), "Liên kết đặt lại mật khẩu đã được gửi đến email của bạn.", null));
        } catch (UsernameNotFoundException e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException(e.getMessage(), e);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ResponseObject> resetPasswordWithToken(@RequestBody ResetPasswordWithTokenRequest request) {
        try {
            authenticationService.resetPasswordWithToken(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok()
                    .body(new ResponseObject(HttpStatus.OK.value(), "Đặt lại mật khẩu thành công", null));
        } catch (Exception e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException(e.getMessage(), e);
        }
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "api")
    @Transactional
    public ResponseEntity<ResponseObject> logout() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User user = (User) authentication.getPrincipal();

            user.incrementTokenVersion();
            userRepository.save(user);

            refreshTokenRepository.deleteByUser(user);

            return ResponseEntity.ok().body(new ResponseObject(HttpStatus.OK.value(), "Logout successful", null));
        } catch (Exception e) {
            // Fixed: Preserve stack trace
            throw new InternalServerErrorException("Logout failed: " + e.getMessage(), e);
        }
    }

    @PostMapping("/google-login")
    public ResponseEntity<ResponseObject> loginWithGoogle(@RequestBody GoogleLoginRequest request) {
        try {
            // Validate request
            if (request == null) {
                throw new BadRequestException("Request body cannot be null");
            }

            if (request.getIdToken() == null || request.getIdToken().isBlank()) {
                throw new BadRequestException("Google ID token cannot be null or empty");
            }

            UserResponse userResponse = authenticationService.authenticateWithGoogle(request);
            return ResponseEntity.ok()
                    .body(new ResponseObject(HttpStatus.OK.value(), GOOGLE_LOGIN_SUCCESSFUL, userResponse));
        } catch (IllegalArgumentException e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException("Invalid token format: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            // Fixed: Preserve stack trace
            throw new UnauthorizedException("Google login failed: " + e.getMessage(), e);
        }
    }

    @GetMapping("/oauth2/success")
    public ResponseEntity<ResponseObject> oauth2LoginSuccess(Authentication authentication) {
        try {
            if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
                OAuth2User oAuth2User = oauthToken.getPrincipal();

                // Extract user information from OAuth2User
                String email = oAuth2User.getAttribute("email");
                String name = oAuth2User.getAttribute("name");

                if (email == null) {
                    throw new BadRequestException("Email not provided by OAuth2 provider");
                }

                // Authenticate with OAuth2
                UserResponse userResponse =
                        authenticationService.authenticateWithOAuth2(email, name != null ? name : email);

                return ResponseEntity.ok()
                        .body(new ResponseObject(HttpStatus.OK.value(), OAUTH2_LOGIN_SUCCESSFUL, userResponse));
            } else {
                throw new UnauthorizedException("Not an OAuth2 authentication");
            }
        } catch (Exception e) {
            // Fixed: Preserve stack trace
            throw new InternalServerErrorException("OAuth2 login failed: " + e.getMessage(), e);
        }
    }

    @GetMapping("/oauth2/failure")
    public ResponseEntity<ResponseObject> oauth2LoginFailure() {
        throw new InternalServerErrorException("OAuth2 login failed");
    }

    @PostMapping("/verify")
    public ResponseEntity<ResponseObject> verifyAccount(@RequestParam String token) {
        try {
            authenticationService.verifyAccount(token);
            return ResponseEntity.ok()
                    .body(new ResponseObject(HttpStatus.OK.value(), "Xác thực tài khoản thành công", null));
        } catch (BadRequestException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ResponseObject(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null));
        }
    }

    @PostMapping("/facebook-login")
    public ResponseEntity<ResponseObject> loginWithFacebook(
            @RequestBody FacebookLoginRequest request) {
        try {
            // Validate request
            if (request == null) {
                return ResponseEntity.badRequest()
                        .body(new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Request body cannot be null", null));
            }

            if (request.getAccessToken() == null
                    || request.getAccessToken().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(new ResponseObject(
                                HttpStatus.BAD_REQUEST.value(), "Facebook access token cannot be null or empty", null));
            }

            UserResponse userResponse = authenticationService.authenticateWithFacebook(request);
            return ResponseEntity.ok()
                    .body(new ResponseObject(HttpStatus.OK.value(), FACEBOOK_LOGIN_SUCCESSFUL, userResponse));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject(
                            HttpStatus.BAD_REQUEST.value(), "Invalid token format: " + e.getMessage(), null));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ResponseObject(
                            HttpStatus.UNAUTHORIZED.value(), "Facebook login failed: " + e.getMessage(), null));
        }
    }

    @PostMapping("/change-password")
    @SecurityRequirement(name = "api")
    public ResponseEntity<ResponseObject> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        try {
            authenticationService.changeUserPassword(request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok()
                    .body(new ResponseObject(HttpStatus.OK.value(), "Password changed successfully", null));
        } catch (UsernameNotFoundException e) {
            // Fixed: Preserve stack trace
            throw new NotFoundException("User not found", e);
        } catch (BadRequestException e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException(e.getMessage(), e);
        } catch (Exception e) {
            // Fixed: Preserve stack trace
            throw new InternalServerErrorException("Failed to change password: " + e.getMessage(), e);
        }
    }
}