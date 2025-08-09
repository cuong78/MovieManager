package com.group5.movietheater.serviceimpl;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserActivityLogRepository userActivityLogRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPhone("0123456789");
        user.setIdentityCard("123456789");
        user.setPassword("oldpass");
        user.setFullName("Test User");
        user.setAddress("Address");
        user.setGender(com.group5.movietheater.enums.Gender.MALE);
        user.setDateOfBirth(LocalDate.of(2000, 1, 1));

        updateRequest = new UserUpdateRequest();
        updateRequest.setEmail("test@example.com");
        updateRequest.setPhone("0123456789");
        updateRequest.setIdentityCard("123456789");
        updateRequest.setPassword("newpass");
        updateRequest.setFullName("Test User");
        updateRequest.setAddress("Address");
        updateRequest.setGender(com.group5.movietheater.enums.Gender.MALE);
        updateRequest.setDateOfBirth(LocalDate.of(2000, 1, 1));
    }

    @Test
    void testGetAllUsers() {
        when(userRepository.findAll(any(PageRequest.class))).thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(user)));
        MemberResponse memberResponse = new MemberResponse();
        when(userMapper.toUserResponse(user)).thenReturn(memberResponse);
        List<MemberResponse> result = userService.getAllUsers(0, 10);
        assertEquals(1, result.size());
        assertSame(memberResponse, result.get(0));
    }

    @Test
    void testGetUserProfile_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        MemberResponse memberResponse = new MemberResponse();
        when(userMapper.toUserResponse(user)).thenReturn(memberResponse);
        MemberResponse result = userService.getUserProfile("testuser");
        assertSame(memberResponse, result);
    }

    @Test
    void testGetUserProfile_NotFound() {
        when(userRepository.findByUsername("notfound")).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> userService.getUserProfile("notfound"));
        assertTrue(ex.getMessage().contains("User not found with username: notfound"));
    }

    @Test
    void testGetUserInfoByPhoneNumber_Success() {
        when(userRepository.findByPhone("0123456789")).thenReturn(Optional.of(user));
        UserInfoResponse infoResponse = new UserInfoResponse();
        when(userMapper.toUserInfoResponse(user)).thenReturn(infoResponse);
        UserInfoResponse result = userService.getUserInfoByPhoneNumber("0123456789");
        assertSame(infoResponse, result);
    }

    @Test
    void testGetUserInfoByPhoneNumber_NotFound() {
        when(userRepository.findByPhone("000")).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> userService.getUserInfoByPhoneNumber("000"));
        assertTrue(ex.getMessage().contains("User not found with phone number: 000"));
    }

    @Test
    void testUpdateUserProfile_Success_AllFields() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        lenient().when(userRepository.existsByEmailAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        lenient().when(userRepository.existsByPhoneAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        lenient().when(userRepository.existsByIdentityCardAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedpass");
        when(userRepository.save(any(User.class))).thenReturn(user);
        MemberResponse memberResponse = new MemberResponse();
        when(userMapper.toUserResponse(user)).thenReturn(memberResponse);

        MemberResponse result = userService.updateUserProfile("testuser", updateRequest);
        assertSame(memberResponse, result);
        verify(userActivityLogRepository, atLeastOnce()).save(any(UserActivityLog.class));
    }

    @Test
    void testUpdateUserProfile_EmailConflict() {
        // Set different email in request to trigger conflict check
        updateRequest.setEmail("different@example.com");
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndUserIdNot("different@example.com", 1L)).thenReturn(true);
        
        ConflictException ex = assertThrows(ConflictException.class, () -> userService.updateUserProfile("testuser", updateRequest));
        assertTrue(ex.getMessage().contains("Email already in use"));
        verify(userActivityLogRepository, atLeastOnce()).save(any(UserActivityLog.class));
    }

    @Test
    void testUpdateUserProfile_PhoneConflict() {
        // Set different phone in request to trigger conflict check
        updateRequest.setPhone("9876543210");
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        lenient().when(userRepository.existsByEmailAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        when(userRepository.existsByPhoneAndUserIdNot("9876543210", 1L)).thenReturn(true);
        
        ConflictException ex = assertThrows(ConflictException.class, () -> userService.updateUserProfile("testuser", updateRequest));
        assertTrue(ex.getMessage().contains("Phone number already in use"));
        verify(userActivityLogRepository, atLeastOnce()).save(any(UserActivityLog.class));
    }

    @Test
    void testUpdateUserProfile_IdentityCardConflict() {
        // Set different identity card in request to trigger conflict check
        updateRequest.setIdentityCard("987654321");
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        lenient().when(userRepository.existsByEmailAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        lenient().when(userRepository.existsByPhoneAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        when(userRepository.existsByIdentityCardAndUserIdNot("987654321", 1L)).thenReturn(true);
        
        ConflictException ex = assertThrows(ConflictException.class, () -> userService.updateUserProfile("testuser", updateRequest));
        assertTrue(ex.getMessage().contains("Identity card already in use"));
        verify(userActivityLogRepository, atLeastOnce()).save(any(UserActivityLog.class));
    }

    @Test
    void testUpdateUserProfile_NotFound() {
        when(userRepository.findByUsername("notfound")).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> userService.updateUserProfile("notfound", updateRequest));
        assertTrue(ex.getMessage().contains("User not found with username: notfound"));
    }

    @Test
    void testUpdateUserProfile_NoPasswordUpdate() {
        updateRequest.setPassword("");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        lenient().when(userRepository.existsByEmailAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        lenient().when(userRepository.existsByPhoneAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        lenient().when(userRepository.existsByIdentityCardAndUserIdNot(anyString(), anyLong())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);
        MemberResponse memberResponse = new MemberResponse();
        when(userMapper.toUserResponse(user)).thenReturn(memberResponse);
        
        MemberResponse result = userService.updateUserProfile("testuser", updateRequest);
        assertSame(memberResponse, result);
        verify(userActivityLogRepository, atLeastOnce()).save(any(UserActivityLog.class));
    }

    @Test
    void testFindByUsername_Found() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        User result = userService.findByUsername("testuser");
        assertSame(user, result);
    }

    @Test
    void testFindByUsername_NotFound() {
        when(userRepository.findByUsername("notfound")).thenReturn(Optional.empty());
        User result = userService.findByUsername("notfound");
        assertNull(result);
    }

    @Test
    void testGetUserPageCount_Valid() {
        when(userRepository.count()).thenReturn(25L);
        ResponseObject result = userService.getUserPageCount(10);
        assertEquals(200, result.getStatusCode());
        assertEquals("Total pages for users", result.getMessage());
        assertEquals(3, result.getData());
    }

    @Test
    void testGetUserPageCount_InvalidSize() {
        ResponseObject result = userService.getUserPageCount(0);
        assertEquals(400, result.getStatusCode());
        assertEquals("Size must be greater than 0", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testGetUserNameById_Found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        String name = userService.getUserNameById(1L);
        assertEquals("Test User", name);
    }

    @Test
    void testGetUserNameById_NotFound() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> userService.getUserNameById(2L));
        assertTrue(ex.getMessage().contains("User không tồn tại"));
    }
}
