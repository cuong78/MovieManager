package com.group5.movietheater.controller;

import com.group5.movietheater.dto.request.ChatRequest;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.serviceimpl.ChatService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/chat-with-User")
    @SecurityRequirement(name = "api")
    String chatUser(@RequestBody ChatRequest chatRequest,  HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal(); // Spring Security trả về User đã đăng nhập
        String username = user.getUsername(); // Lấy username

        return chatService.chat(chatRequest,username,request);
    }

    @PostMapping("/chat-with-guest")
    String chatGuest(@RequestBody ChatRequest chatRequest, HttpServletRequest request) {
        // Không cần lấy sessionId ở đây nữa vì đã xử lý trong service
        return chatService.chat(chatRequest, null, request);
    }


}
