package com.group5.movietheater.config;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.group5.movietheater.dto.response.UserResponse;
import com.group5.movietheater.service.AuthenticationService;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private AuthenticationService authenticationService;

    @Value("${frontend.url.base}")
    private String frontendUrl;

    // Code lỏ
    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (email == null) {
            response.sendRedirect(frontendUrl+"login?error=missing_email");
            return;
        }

        try {

            UserResponse userResponse = authenticationService.getUserResponse(email, name);

            String redirectUrl = frontendUrl+"login?token=" + userResponse.getToken() + "&refreshToken="
                    + userResponse.getRefreshToken();
            response.sendRedirect(redirectUrl);

        } catch (Exception e) {

            response.sendRedirect(
                    frontendUrl+"login?error=" + e.getMessage().replace(" ", "_"));
        }
    }
}
