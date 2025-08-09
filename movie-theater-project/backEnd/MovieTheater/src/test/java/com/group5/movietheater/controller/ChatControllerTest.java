package com.group5.movietheater.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.group5.movietheater.dto.request.ChatRequest;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.serviceimpl.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ChatService chatService;

    @InjectMocks
    private ChatController chatController;

    private MockHttpServletRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(chatController).build();
        mockRequest = new MockHttpServletRequest();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext(); // Clean up security context
    }

    // Utility method to simulate authentication
    private void setupAuthenticatedUser(String username) {
        User user = mock(User.class);
        when(user.getUsername()).thenReturn(username);

        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void chatUser_ShouldReturnServiceResponse() throws Exception {
        // Arrange
        String username = "testUser";
        setupAuthenticatedUser(username);

        ChatRequest chatRequest = new ChatRequest("Hello");
        String expectedResponse = "Mocked response";

        when(chatService.chat(eq(chatRequest), eq(username), any(HttpServletRequest.class)))
                .thenReturn(expectedResponse);

        // Act & Assert
        mockMvc.perform(post("/api/chat-with-User")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chatRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse));

        verify(chatService).chat(eq(chatRequest), eq(username), any(HttpServletRequest.class));
    }

    @Test
    void chatGuest_ShouldReturnServiceResponse() throws Exception {
        // Arrange
        ChatRequest chatRequest = new ChatRequest("Hi guest");
        String expectedResponse = "Guest response";

        when(chatService.chat(eq(chatRequest), isNull(), any(HttpServletRequest.class)))
                .thenReturn(expectedResponse);

        // Act & Assert
        mockMvc.perform(post("/api/chat-with-guest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chatRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse));

        verify(chatService).chat(eq(chatRequest), isNull(), any(HttpServletRequest.class));
    }
}

