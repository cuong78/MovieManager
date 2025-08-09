package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.EmployeeCreateRequest;
import com.group5.movietheater.dto.request.EmployeeUpdateRequest;
import com.group5.movietheater.dto.response.EmployeeResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.enums.Gender;
import com.group5.movietheater.enums.UserStatus;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.RoleRepository;
import com.group5.movietheater.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class EmployeeServiceImplTest {

    @InjectMocks
    private EmployeeServiceImpl service;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    private Role employeeRole;

    @BeforeEach
    void setup() {
        employeeRole = new Role();
        employeeRole.setName(PredefinedRole.EMPLOYEE_ROLE);
    }

    @Test
    void getAllEmployees_RoleExists_ReturnsList() {
        when(roleRepository.findByName(PredefinedRole.EMPLOYEE_ROLE)).thenReturn(Optional.of(employeeRole));
        Page<User> page = new PageImpl<>(List.of(mockUser()));
        when(userRepository.findByRolesContainingAndStatus(eq(employeeRole), eq(UserStatus.ACTIVE), any()))
                .thenReturn(page);

        List<EmployeeResponse> result = service.getAllEmployees(0, 10);
        assertEquals(1, result.size());
    }

    @Test
    void getAllEmployees_RoleNotFound_ThrowsException() {
        when(roleRepository.findByName(PredefinedRole.EMPLOYEE_ROLE)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getAllEmployees(0, 10));
    }

    @Test
    void deactivateEmployee_ValidEmployee_UpdatesStatus() {
        User user = mockUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        EmployeeResponse result = service.deactivateEmployee(1L);
        assertEquals(UserStatus.DISABLED, user.getStatus());
        assertEquals(user.getUserId(), result.getUserId());
    }

    @Test
    void deactivateEmployee_NotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.deactivateEmployee(1L));
    }

    @Test
    void deactivateEmployee_NotEmployee_ThrowsException() {
        User user = mockUser();
        user.setRoles(Set.of()); // không có role
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> service.deactivateEmployee(1L));
    }

    @Test
    void createEmployee_UsernameExists_ThrowsException() {
        EmployeeCreateRequest req = mockCreateRequest();
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createEmployee(req));
    }

    @Test
    void createEmployee_RoleMissing_ThrowsException() {
        EmployeeCreateRequest req = mockCreateRequest();
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(false);
        when(roleRepository.findByName(PredefinedRole.EMPLOYEE_ROLE)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.createEmployee(req));
    }

    @Test
    void createEmployee_Success_ReturnsEmployeeResponse() {
        EmployeeCreateRequest req = mockCreateRequest();
        when(userRepository.existsByUsername(req.getUsername())).thenReturn(false);
        when(roleRepository.findByName(PredefinedRole.EMPLOYEE_ROLE)).thenReturn(Optional.of(employeeRole));
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponse res = service.createEmployee(req);
        assertEquals(req.getFullName(), res.getFullName());
    }

    @Test
    void getEmployeeById_Success() {
        User user = mockUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        EmployeeResponse res = service.getEmployeeById(1L);
        assertEquals(user.getUserId(), res.getUserId());
    }

    @Test
    void getEmployeeById_NotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getEmployeeById(1L));
    }

    @Test
    void getEmployeeById_NotEmployee_ThrowsException() {
        User user = mockUser();
        user.setRoles(Set.of()); // không phải employee
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> service.getEmployeeById(1L));
    }

    @Test
    void updateEmployee_Success_WithoutPassword() {
        User user = mockUser();
        EmployeeUpdateRequest req = mockUpdateRequest();
        req.setPassword(null);
        req.setConfirmPassword(null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponse res = service.updateEmployee(1L, req, user);
        assertEquals(req.getFullName(), res.getFullName());
    }

    @Test
    void updateEmployee_WithPassword_Success() {
        User user = mockUser();
        EmployeeUpdateRequest req = mockUpdateRequest();
        req.setPassword("abc");
        req.setConfirmPassword("abc");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(any())).thenReturn("encoded123");
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponse res = service.updateEmployee(1L, req, user);
        assertEquals("encoded123", user.getPassword());
        assertEquals(req.getEmail(), res.getEmail());
    }

    @Test
    void updateEmployee_AccessDenied_ThrowsException() {
        User target = mockUser(); target.setUserId(2L);
        User current = mockUser(); current.setUserId(3L); // khác id

        when(userRepository.findById(2L)).thenReturn(Optional.of(target));
        assertThrows(IllegalArgumentException.class, () -> service.updateEmployee(2L, mockUpdateRequest(), current));
    }

    @Test
    void updateEmployee_NotEmployee_ThrowsException() {
        User user = mockUser(); user.setRoles(Set.of());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> service.updateEmployee(1L, mockUpdateRequest(), user));
    }

    @Test
    void getEmployeePageCount_SizeZero_ReturnsBadRequest() {
        ResponseObject res = service.getEmployeePageCount(0);

        assertEquals("Size must be greater than 0", res.getMessage());
        assertNull(res.getData());
    }


    @Test
    void getEmployeePageCount_RoleNotFound_ThrowsException() {
        when(roleRepository.findByName(PredefinedRole.EMPLOYEE_ROLE)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getEmployeePageCount(10));
    }

    @Test
    void getEmployeePageCount_Valid_ReturnsResponse() {
        when(roleRepository.findByName(PredefinedRole.EMPLOYEE_ROLE)).thenReturn(Optional.of(employeeRole));
        when(userRepository.countByRolesContaining(employeeRole)).thenReturn(21L);

        ResponseObject res = service.getEmployeePageCount(10);
        assertEquals(3, res.getData()); // ceil(21/10) = 3
    }

    private User mockUser() {
        User user = new User();
        user.setUserId(1L);
        user.setFullName("Test User");
        user.setIdentityCard("123456");
        user.setEmail("test@example.com");
        user.setPhone("0123456789");
        user.setAddress("123 Main St");
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(employeeRole));
        return user;
    }

    private EmployeeCreateRequest mockCreateRequest() {
        return EmployeeCreateRequest.builder()
                .username("testuser")
                .password("123")
                .confirmPassword("123")
                .fullName("Test User")
                .email("test@example.com")
                .phone("0123456789")
                .address("Address")
                .identityCard("123456")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .gender(Gender.MALE)
                .build();
    }

    private EmployeeUpdateRequest mockUpdateRequest() {
        EmployeeUpdateRequest req = new EmployeeUpdateRequest();
        req.setFullName("Updated");
        req.setEmail("update@example.com");
        req.setPhone("0999999999");
        req.setAddress("Updated St");
        req.setIdentityCard("999999");
        req.setDateOfBirth(LocalDate.of(1990, 1, 1));
        req.setGender(Gender.FEMALE);
        return req;
    }
}
