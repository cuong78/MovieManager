package com.group5.movietheater.controller;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.EmployeeCreateRequest;
import com.group5.movietheater.dto.request.EmployeeUpdateRequest;
import com.group5.movietheater.dto.response.EmployeeResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.exception.exceptions.ForbiddenException;
import com.group5.movietheater.service.EmployeeService;
import com.group5.movietheater.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class EmployeeControllerTest {

    @InjectMocks
    private EmployeeController controller;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private UserService userService;

    private void mockSecurityContext(String username) {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(username);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    private User mockUserWithRole(String roleName, Long userId) {
        Role role = new Role();
        role.setName(roleName);
        User user = new User();
        user.setUserId(userId);
        user.setUsername("testuser");
        user.setRoles(Set.of(role));
        return user;
    }


    @Test
    public void getAllEmployees_Employee_ReturnsSelfOnly() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole(PredefinedRole.EMPLOYEE_ROLE, 5L);
        when(userService.findByUsername("testuser")).thenReturn(user);

        EmployeeResponse emp = new EmployeeResponse();
        when(employeeService.convertToEmployeeResponse(user)).thenReturn(emp);

        ResponseEntity<ResponseObject> res = controller.getAllEmployees(0, 10);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(1, ((List<?>) res.getBody().getData()).size());
    }

    @Test
    public void getAllEmployees_Unauthorized_ThrowsForbiddenException() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole("GUEST", 3L);
        when(userService.findByUsername("testuser")).thenReturn(user);

        assertThrows(ForbiddenException.class, () -> controller.getAllEmployees(0, 10));
    }

    @Test
    public void deactivateEmployee_ValidId_ReturnsSuccess() {
        EmployeeResponse emp = new EmployeeResponse();
        when(employeeService.deactivateEmployee(1L)).thenReturn(emp);

        ResponseEntity<ResponseObject> res = controller.deactivateEmployee(1L);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void addEmployee_ValidPassword_ReturnsCreated() {
        EmployeeCreateRequest req = new EmployeeCreateRequest();
        req.setPassword("abc123");
        req.setConfirmPassword("abc123");

        EmployeeResponse emp = new EmployeeResponse();
        when(employeeService.createEmployee(req)).thenReturn(emp);

        ResponseEntity<ResponseObject> res = controller.addEmployee(req);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());
    }

    @Test
    public void addEmployee_PasswordMismatch_ThrowsException() {
        EmployeeCreateRequest req = new EmployeeCreateRequest();
        req.setPassword("abc123");
        req.setConfirmPassword("wrong");

        assertThrows(IllegalArgumentException.class, () -> controller.addEmployee(req));
    }

    @Test
    public void getEmployeeById_EmployeeOwnProfile_ReturnsSuccess() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole(PredefinedRole.EMPLOYEE_ROLE, 5L);
        when(userService.findByUsername("testuser")).thenReturn(user);
        EmployeeResponse emp = new EmployeeResponse();
        when(employeeService.getEmployeeById(5L)).thenReturn(emp);

        ResponseEntity<ResponseObject> res = controller.getEmployeeById(5L);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void getEmployeeById_EmployeeOtherProfile_ReturnsForbidden() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole(PredefinedRole.EMPLOYEE_ROLE, 5L);
        when(userService.findByUsername("testuser")).thenReturn(user);

        ResponseEntity<ResponseObject> res = controller.getEmployeeById(7L);
        assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
    }

    @Test
    public void getEmployeeById_AdminOrManager_ReturnsSuccess() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole(PredefinedRole.MANAGER_ROLE, 1L);
        when(userService.findByUsername("testuser")).thenReturn(user);

        EmployeeResponse emp = new EmployeeResponse();
        when(employeeService.getEmployeeById(3L)).thenReturn(emp);

        ResponseEntity<ResponseObject> res = controller.getEmployeeById(3L);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void getEmployeeById_NullUser_ThrowsForbiddenException() {
        mockSecurityContext("testuser");
        when(userService.findByUsername("testuser")).thenReturn(null);
        assertThrows(ForbiddenException.class, () -> controller.getEmployeeById(1L));
    }

    @Test
    public void updateEmployee_ValidUpdate_ReturnsSuccess() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole(PredefinedRole.EMPLOYEE_ROLE, 5L);
        when(userService.findByUsername("testuser")).thenReturn(user);

        EmployeeUpdateRequest req = new EmployeeUpdateRequest();
        req.setPassword("abc");
        req.setConfirmPassword("abc");

        EmployeeResponse emp = new EmployeeResponse();
        when(employeeService.updateEmployee(5L, req, user)).thenReturn(emp);

        ResponseEntity<ResponseObject> res = controller.updateEmployee(5L, req);
        assertEquals(HttpStatus.OK, res.getStatusCode());
    }

    @Test
    public void updateEmployee_PasswordMismatch_ThrowsException() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole(PredefinedRole.EMPLOYEE_ROLE, 5L);
        when(userService.findByUsername("testuser")).thenReturn(user);

        EmployeeUpdateRequest req = new EmployeeUpdateRequest();
        req.setPassword("abc");
        req.setConfirmPassword("xyz");

        assertThrows(IllegalArgumentException.class, () -> controller.updateEmployee(5L, req));
    }

    @Test
    public void updateEmployee_DifferentEmployee_ThrowsForbiddenException() {
        mockSecurityContext("testuser");

        User user = mockUserWithRole(PredefinedRole.EMPLOYEE_ROLE, 5L);
        when(userService.findByUsername("testuser")).thenReturn(user);

        EmployeeUpdateRequest req = new EmployeeUpdateRequest();
        req.setPassword("abc");
        req.setConfirmPassword("abc");

        assertThrows(ForbiddenException.class, () -> controller.updateEmployee(7L, req));
    }

    @Test
    public void updateEmployee_NullUser_ThrowsForbiddenException() {
        mockSecurityContext("testuser");
        when(userService.findByUsername("testuser")).thenReturn(null);
        EmployeeUpdateRequest req = new EmployeeUpdateRequest();
        assertThrows(ForbiddenException.class, () -> controller.updateEmployee(1L, req));
    }

    @Test
    public void getEmployeePageCount_ReturnsSuccess() {
        ResponseObject resObj = new ResponseObject(0, "OK", 5);
        when(employeeService.getEmployeePageCount(10)).thenReturn(resObj);

        ResponseEntity<ResponseObject> res = controller.getEmployeePageCount(10);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(5, res.getBody().getData());
    }
}
