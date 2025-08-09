     package com.group5.movietheater.controller;

     import com.fasterxml.jackson.databind.ObjectMapper;
     import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
     import com.group5.movietheater.dto.request.CustomerFilterRequest;
     import com.group5.movietheater.dto.request.UserUpdateRequest;
     import com.group5.movietheater.dto.response.CustomerDetailedResponse;
     import com.group5.movietheater.dto.response.MemberResponse;
     import com.group5.movietheater.dto.response.ResponseObject;
     import com.group5.movietheater.dto.response.UserInfoResponse;
     import com.group5.movietheater.enums.Gender;
     import com.group5.movietheater.exception.APIHandle;
     import com.group5.movietheater.exception.exceptions.BadRequestException;
     import com.group5.movietheater.exception.exceptions.ConflictException;
     import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
     import com.group5.movietheater.service.CustomerFilterService;
     import com.group5.movietheater.service.UserService;
     import org.junit.jupiter.api.BeforeEach;
     import org.junit.jupiter.api.Test;
     import org.mockito.InjectMocks;
     import org.mockito.Mock;
     import org.mockito.MockitoAnnotations;
     import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
     import org.springframework.data.domain.Page;
     import org.springframework.data.domain.PageImpl;
     import org.springframework.data.domain.PageRequest;
     import org.springframework.http.HttpStatus;
     import org.springframework.http.MediaType;
     import org.springframework.security.core.Authentication;
     import org.springframework.security.test.context.support.WithMockUser;
     import org.springframework.test.web.servlet.MockMvc;
     import org.springframework.test.web.servlet.setup.MockMvcBuilders;

     import java.math.BigDecimal;
     import java.time.LocalDate;
     import java.time.LocalDateTime;
     import java.util.ArrayList;
     import java.util.Arrays;
     import java.util.List;

     import static org.mockito.ArgumentMatchers.*;
     import static org.mockito.Mockito.*;
     import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
     import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

     public class UserControllerTest {

        private MockMvc mockMvc;

        @Mock
        private UserService userService;
        @Mock
        private CustomerFilterService customerFilterService;
        @Mock
        private Authentication authentication;

        @InjectMocks
        private UserController userController;

        private ObjectMapper objectMapper = new ObjectMapper();

        @BeforeEach
        void setUp() {
            MockitoAnnotations.openMocks(this);
            mockMvc = MockMvcBuilders.standaloneSetup(userController).setControllerAdvice(new APIHandle()).build();
            objectMapper.registerModule(new JavaTimeModule()); // For handling LocalDate serialization
        }

         @Test
         void testGetUserInfoByPhone_Success() throws Exception {
             // Arrange
             String phone = "1234567890";
             UserInfoResponse userInfo = new UserInfoResponse(1L, "Test User", "test@example.com", "123456789");

             when(userService.getUserInfoByPhoneNumber(anyString())).thenReturn(userInfo);

             // Act & Assert
             mockMvc.perform(get("/api/users/getByPhone")
                             .param("phone", phone))
                     .andExpect(status().isOk())
                     .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                     .andExpect(jsonPath("$.message").value("Get users information successfully"))
                     .andExpect(jsonPath("$.data.userId").value(1))
                     .andExpect(jsonPath("$.data.fullName").value("Test User"))
                     .andExpect(jsonPath("$.data.email").value("test@example.com"))
                     .andExpect(jsonPath("$.data.identityCard").value("123456789"));

             verify(userService, times(1)).getUserInfoByPhoneNumber(phone);
         }

         @Test
        void testGetAllUsers_Success() throws Exception {
            // Arrange
            List<MemberResponse> users = new ArrayList<>();
            MemberResponse user1 = MemberResponse.builder()
                    .userId(1L)
                    .username("user1")
                    .fullName("User One")
                    .build();
            MemberResponse user2 = MemberResponse.builder()
                    .userId(2L)
                    .username("user2")
                    .fullName("User Two")
                    .build();
            users.add(user1);
            users.add(user2);

            when(userService.getAllUsers(anyInt(), anyInt())).thenReturn(users);

            // Act & Assert
            mockMvc.perform(get("/api/users")
                    .param("page", "0")
                    .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                    .andExpect(jsonPath("$.message").value("Get all users successfully"))
                    .andExpect(jsonPath("$.data[0].userId").value(1))
                    .andExpect(jsonPath("$.data[1].userId").value(2));

            verify(userService, times(1)).getAllUsers(0, 10);
        }

        @Test
        void testGetAllUsers_EmptyList() throws Exception {
            // Arrange
            List<MemberResponse> users = new ArrayList<>();

            when(userService.getAllUsers(anyInt(), anyInt())).thenReturn(users);

            // Act & Assert
            mockMvc.perform(get("/api/users")
                    .param("page", "0")
                    .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                    .andExpect(jsonPath("$.message").value("Empty list!"));

            verify(userService, times(1)).getAllUsers(0, 10);
        }

        @Test
        void testGetCurrentUserProfile_Success() throws Exception {
            // Arrange
            String username = "testuser";
            MemberResponse userProfile = MemberResponse.builder()
                    .userId(1L)
                    .username(username)
                    .fullName("Test User")
                    .build();

            when(authentication.getName()).thenReturn(username);
            when(userService.getUserProfile(anyString())).thenReturn(userProfile);

            // Act & Assert
            mockMvc.perform(get("/api/users/profile")
                    .principal(authentication))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                    .andExpect(jsonPath("$.message").value("Get profile successfully"))
                    .andExpect(jsonPath("$.data.userId").value(1))
                    .andExpect(jsonPath("$.data.username").value(username));

            verify(userService, times(1)).getUserProfile(username);
        }

        @Test
        void testUpdateProfile_Success() throws Exception {
            // Arrange
            String username = "testuser";
            UserUpdateRequest request = new UserUpdateRequest();

            request.setFullName("Updated User");
            request.setPassword("NewPassword123!");
            request.setDateOfBirth(LocalDate.of(1990, 1, 1));
            request.setGender(Gender.MALE);
            request.setEmail("updateduser@example.com");
            request.setIdentityCard("123456789");
            request.setPhone("0123456789");
            request.setAddress("123 Test St");


            MemberResponse updatedUser = MemberResponse.builder()
                    .userId(1L)
                    .username(username)
                    .fullName("Updated User")
                    .build();

            when(authentication.getName()).thenReturn(username);
            when(userService.updateUserProfile(anyString(), any(UserUpdateRequest.class))).thenReturn(updatedUser);

            // Act & Assert
            mockMvc.perform(put("/api/users/profile")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .principal(authentication))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                    .andExpect(jsonPath("$.message").value("Profile updated successfully"))
                    .andExpect(jsonPath("$.data.userId").value(1))
                    .andExpect(jsonPath("$.data.username").value(username));

            verify(userService, times(1)).updateUserProfile(eq(username), any(UserUpdateRequest.class));

        }

        @Test
        void testUpdateProfile_ConflictException() throws Exception {
            // Arrange
            String username = "testuser";
            UserUpdateRequest request = new UserUpdateRequest();
            request.setFullName("Test User");
            request.setDateOfBirth(LocalDate.of(1990, 1, 1));
            request.setGender(Gender.MALE);
            request.setEmail("test@example.com");
            request.setIdentityCard("123456789");
            request.setPhone("0123456789");
            request.setAddress("123 Test Street");

            when(authentication.getName()).thenReturn(username);
            when(userService.updateUserProfile(anyString(), any(UserUpdateRequest.class)))
                    .thenThrow(new ConflictException("Email already exists"));

            // Act & Assert
            mockMvc.perform(put("/api/users/profile")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
                    .principal(authentication))
                    .andExpect(status().isConflict());

            verify(userService, times(1)).updateUserProfile(eq(username), any(UserUpdateRequest.class));

        }


         @Test
         @WithMockUser(authorities = {"USER_MANAGE"})
         void testUpdateProfile_BadRequestException() throws Exception {
             // Arrange
             String username = "testuser";
             UserUpdateRequest request = new UserUpdateRequest();
             request.setFullName("Name");
             request.setDateOfBirth(LocalDate.of(1990, 1, 1));
             request.setGender(Gender.MALE);
             request.setEmail("test@example.com");
             request.setPhone("0123456789");
             request.setAddress("123 Test Street");
             request.setIdentityCard("123456789");
             request.setPassword("newpass123");

             when(authentication.getName()).thenReturn(username);
             when(userService.updateUserProfile(eq(username), any(UserUpdateRequest.class)))
                     .thenThrow(new RuntimeException("Invalid data"));

             // Act & Assert
             mockMvc.perform(put("/api/users/profile")
                             .contentType(MediaType.APPLICATION_JSON)
                             .content(objectMapper.writeValueAsString(request))
                             .principal(authentication))
                     .andExpect(status().isBadRequest())
                     .andExpect(jsonPath("$.statusCode").value(HttpStatus.BAD_REQUEST.value()))
                     .andExpect(jsonPath("$.message").value("Invalid data"));

             verify(userService, times(1)).updateUserProfile(eq(username), any(UserUpdateRequest.class));
         }


         @Test
        void testGetUserPageCount_Success() throws Exception {
            // Arrange
            ResponseObject responseObject = new ResponseObject(HttpStatus.OK.value(), "User page count retrieved successfully", 5);
            when(userService.getUserPageCount(anyInt())).thenReturn(responseObject);

            // Act & Assert
            mockMvc.perform(get("/api/users/page-count")
                    .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusCode").value(HttpStatus.OK.value()))
                    .andExpect(jsonPath("$.message").value("User page count retrieved successfully"))
                    .andExpect(jsonPath("$.data").value(5));

            verify(userService, times(1)).getUserPageCount(10);
        }
         @Test
         void testUpdateProfile_ResourceNotFoundException() throws Exception {
             // Arrange
             String username = "testuser";
             UserUpdateRequest request = new UserUpdateRequest();
             request.setFullName("John Doe");
             request.setDateOfBirth(LocalDate.of(1990, 1, 1));
             request.setGender(Gender.MALE);
             request.setEmail("john.doe@example.com");
             request.setIdentityCard("123456789");
             request.setPhone("0123456789");
             request.setAddress("123 Main Street");

             // Simulate authenticated user
             when(authentication.getName()).thenReturn(username);

             // Mock service throwing ResourceNotFoundException
             when(userService.updateUserProfile(eq(username), any(UserUpdateRequest.class)))
                     .thenThrow(new ResourceNotFoundException("User not found"));

             // Act & Assert
             mockMvc.perform(put("/api/users/profile")
                             .contentType(MediaType.APPLICATION_JSON)
                             .content(objectMapper.writeValueAsString(request))
                             .principal(authentication))
                     .andExpect(status().isNotFound()) // 404
                     .andExpect(jsonPath("$.statusCode").value(404))
                     .andExpect(jsonPath("$.message").value("User not found"))
                     .andExpect(jsonPath("$.data").doesNotExist());

             verify(userService, times(1)).updateUserProfile(eq(username), any(UserUpdateRequest.class));         }
         @Test
         @WithMockUser(authorities = "USER_MANAGE")
         void testFilterCustomers_Success() throws Exception {
             // Arrange
             CustomerFilterRequest request = CustomerFilterRequest.builder()
                     .keyword("john")
                     .page(0)
                     .size(10)
                     .sortBy("bookingCount")
                     .sortDirection("asc")
                     .build();

             CustomerDetailedResponse customer = CustomerDetailedResponse.builder()
                     .userId(1L)
                     .username("johndoe")
                     .fullName("John Doe")
                     .email("john@example.com")
                     .phone("0123456789")
                     .identityCard("123456789")
                     .address("123 Main St")
                     .dateOfBirth(LocalDate.of(1990, 1, 1))
                     .status("ACTIVE")
                     .roles(List.of("MEMBER"))
                     .loyaltyTier("GOLD")
                     .bookingCount(5)
                     .totalSpending(new BigDecimal("500.00"))
                     .lastOrderDate(LocalDateTime.now())
                     .build();

             Page<CustomerDetailedResponse> page = new PageImpl<>(
                     List.of(customer), PageRequest.of(0, 10), 1
             );

             when(customerFilterService.filterCustomers(any(CustomerFilterRequest.class)))
                     .thenReturn(page);

             // Act & Assert
             mockMvc.perform(post("/api/users/filter")
                             .contentType(MediaType.APPLICATION_JSON)
                             .content(objectMapper.writeValueAsString(request)))
                     .andExpect(status().isOk())
                     .andExpect(jsonPath("$.statusCode").value(200))
                     .andExpect(jsonPath("$.message").value("Filtered customers retrieved successfully"))
                     .andExpect(jsonPath("$.data.content").isArray())
                     .andExpect(jsonPath("$.data.content[0].userId").value(1))
                     .andExpect(jsonPath("$.data.content[0].username").value("johndoe"))
                     .andExpect(jsonPath("$.data.totalItems").value(1))
                     .andExpect(jsonPath("$.data.totalPages").value(1))
                     .andExpect(jsonPath("$.data.currentPage").value(0));

             verify(customerFilterService, times(1)).filterCustomers(any(CustomerFilterRequest.class));
         }
         @Test
         void testGetUserNameById_Success() throws Exception {
             // Arrange
             Long userId = 1L;
             String expectedName = "John Doe";

             when(userService.getUserNameById(userId)).thenReturn(expectedName);

             // Act & Assert
             mockMvc.perform(get("/api/users/{userId}/username", userId))
                     .andExpect(status().isOk())
                     .andExpect(jsonPath("$.statusCode").value(200))
                     .andExpect(jsonPath("$.message").value("Lấy tên người dùng thành công"))
                     .andExpect(jsonPath("$.data").value(expectedName));

             verify(userService, times(1)).getUserNameById(userId);
         }
         @Test
         void testGetUserNameById_NotFound() throws Exception {
             // Arrange
             Long userId = 99L;

             when(userService.getUserNameById(userId))
                     .thenThrow(new ResourceNotFoundException("User không tồn tại"));

             // Act & Assert
             mockMvc.perform(get("/api/users/{userId}/username", userId))
                     .andExpect(status().isNotFound())
                     .andExpect(jsonPath("$.message").value("User không tồn tại"));

             verify(userService, times(1)).getUserNameById(userId);
         }

     }
