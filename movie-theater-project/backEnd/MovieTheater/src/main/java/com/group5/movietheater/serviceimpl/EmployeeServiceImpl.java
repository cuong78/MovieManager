package com.group5.movietheater.serviceimpl;

import java.util.List;
import java.util.Set;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.EmployeeCreateRequest;
import com.group5.movietheater.dto.request.EmployeeUpdateRequest;
import com.group5.movietheater.dto.response.EmployeeResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.enums.UserStatus;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.RoleRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public List<EmployeeResponse> getAllEmployees(int page, int size) {
        Role employeeRole = roleRepository
                .findByName(PredefinedRole.EMPLOYEE_ROLE)
                .orElseThrow(() -> new NotFoundException("Employee role not found"));

        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userRepository.findByRolesContainingAndStatus(employeeRole, UserStatus.ACTIVE, pageable);

        return users.stream().map(this::convertToEmployeeResponse).toList();
    }

    @Override
    @Transactional
    public EmployeeResponse deactivateEmployee(Long id) {
        User employee = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Employee not found"));

        if (!isEmployee(employee)) {
            throw new IllegalArgumentException("User is not an employee");
        }

        employee.setStatus(UserStatus.DISABLED);
        userRepository.save(employee);

        return convertToEmployeeResponse(employee);
    }

    @Override
    @Transactional
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException(
                    "The inputted account is already existed, please choose another account name");
        }

        Role employeeRole = roleRepository
                .findByName(PredefinedRole.EMPLOYEE_ROLE)
                .orElseThrow(() -> new NotFoundException("Employee role not found"));

        User newUser = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .identityCard(request.getIdentityCard())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .status(UserStatus.ACTIVE)
                .locked(false)
                .build();

        newUser.setRoles(Set.of(employeeRole));

        User savedUser = userRepository.save(newUser);
        return convertToEmployeeResponse(savedUser);
    }

    @Override
    public EmployeeResponse convertToEmployeeResponse(User user) {
        return new EmployeeResponse(
                user.getUserId(),
                user.getFullName(), // hoặc user.getName(), tùy theo tên field trong entity
                user.getIdentityCard(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress());
    }

    // Add to UserService.java

    @Override
    public EmployeeResponse getEmployeeById(Long id) {
        User employee = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Employee not found"));

        if (!isEmployee(employee)) {
            throw new IllegalArgumentException("User is not an employee");
        }

        return convertToEmployeeResponse(employee);
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request, User currentUser) {
        User employee = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Employee not found"));

        if (isEmployee(currentUser) && !currentUser.getUserId().equals(id)) {
            throw new IllegalArgumentException("Access denied: Employee can only update their own profile");
        }

        if (!isEmployee(employee)) {
            throw new IllegalArgumentException("User is not an employee");
        }

        employee.setFullName(request.getFullName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setAddress(request.getAddress());
        employee.setIdentityCard(request.getIdentityCard());
        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setGender(request.getGender());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            employee.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updated = userRepository.save(employee);
        return convertToEmployeeResponse(updated);
    }

    // Thêm vào EmployeeService.java
    @Override
    public ResponseObject getEmployeePageCount(int size) {
        if (size <= 0) {
            return new ResponseObject(HttpStatus.BAD_REQUEST.value(), "Size must be greater than 0", null);
        }

        Role employeeRole = roleRepository
                .findByName(PredefinedRole.EMPLOYEE_ROLE)
                .orElseThrow(() -> new NotFoundException("Employee role not found"));

        long totalEmployees = userRepository.countByRolesContaining(employeeRole);
        int totalPages = (int) Math.ceil((double) totalEmployees / size);

        return new ResponseObject(HttpStatus.OK.value(), "Total pages for employees", totalPages);
    }

    private boolean isEmployee(User user) {
        return user.getRoles().stream().anyMatch(role -> PredefinedRole.EMPLOYEE_ROLE.equals(role.getName()));
    }
}
