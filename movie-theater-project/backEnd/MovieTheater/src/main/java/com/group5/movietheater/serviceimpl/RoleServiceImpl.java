package com.group5.movietheater.serviceimpl;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.PermissionsRequest;
import com.group5.movietheater.dto.request.RoleRequest;
import com.group5.movietheater.dto.response.RoleResponse;
import com.group5.movietheater.entity.Permission;
import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.PermissionRepository;
import com.group5.movietheater.repository.RoleRepository;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.service.RoleService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {

    // Fix: Extract duplicate string literals as constants
    private static final String ROLE_NOT_FOUND_MESSAGE = "Role not found";
    private static final String USER_NOT_FOUND_MESSAGE = "User not found";
    private static final String SOME_PERMISSIONS_NOT_FOUND_MESSAGE = "Some permissions not found";

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    @Override
    public RoleResponse createRole(RoleRequest request) {
        if (roleRepository.existsByName(request.getName())) {
            throw new ConflictException("Role name already exists");
        }

        Set<Permission> permissions = permissionRepository.findByNameIn(request.getPermissionNames());
        if (permissions.size() != request.getPermissionNames().size()) {
            throw new NotFoundException(SOME_PERMISSIONS_NOT_FOUND_MESSAGE);
        }

        Role role = Role.builder()
                .name(request.getName())
                .description(request.getDescription())
                .permissions(permissions)
                .build();

        Role savedRole = roleRepository.save(role);
        return mapToResponse(savedRole);
    }

    @Override
    public RoleResponse updateRole(String roleName, RoleRequest request) {
        Role role = roleRepository.findByName(roleName).orElseThrow(() -> new NotFoundException(ROLE_NOT_FOUND_MESSAGE));

        if (!role.getName().equals(request.getName()) && roleRepository.existsByName(request.getName())) {
            throw new ConflictException("New role name already exists");
        }

        Set<Permission> permissions = permissionRepository.findByNameIn(request.getPermissionNames());
        if (permissions.size() != request.getPermissionNames().size()) {
            throw new NotFoundException(SOME_PERMISSIONS_NOT_FOUND_MESSAGE);
        }

        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setPermissions(permissions);

        Role updatedRole = roleRepository.save(role);
        return mapToResponse(updatedRole);
    }

    @Override
    public Page<RoleResponse> getAllRoles(Pageable pageable) {
        return roleRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public RoleResponse getRoleByName(String name) {
        return roleRepository
                .findByName(name)
                .map(this::mapToResponse)
                .orElseThrow(() -> new NotFoundException(ROLE_NOT_FOUND_MESSAGE));
    }

    @Override
    public void deleteRole(String name) {
        Role role = roleRepository.findByName(name).orElseThrow(() -> new NotFoundException(ROLE_NOT_FOUND_MESSAGE));

        long userCount = userRepository.countByRolesContaining(role);
        if (userCount > 0) {
            throw new ConflictException("Cannot delete role assigned to " + userCount + " users");
        }

        roleRepository.delete(role);
    }

    @Override
    public void assignRoleToUser(Long userId, String roleName) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException(USER_NOT_FOUND_MESSAGE));

        Role role = roleRepository.findByName(roleName).orElseThrow(() -> new NotFoundException(ROLE_NOT_FOUND_MESSAGE));

        user.getRoles().add(role);
        userRepository.save(user);
    }

    @Override
    public void removeRoleFromUser(Long userId, String roleName) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException(USER_NOT_FOUND_MESSAGE));

        Role role = roleRepository.findByName(roleName).orElseThrow(() -> new NotFoundException(ROLE_NOT_FOUND_MESSAGE));

        user.getRoles().remove(role);
        userRepository.save(user);
    }

    private RoleResponse mapToResponse(Role role) {
        return RoleResponse.builder()
                .name(role.getName())
                .description(role.getDescription())
                .permissions(
                        role.getPermissions().stream().map(Permission::getName).collect(Collectors.toSet()))
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }

    @Override
    public RoleResponse addPermissionsToRole(String roleName, PermissionsRequest request) {
        Role role = roleRepository.findByName(roleName).orElseThrow(() -> new NotFoundException(ROLE_NOT_FOUND_MESSAGE));

        Set<Permission> newPermissions = permissionRepository.findByNameIn(request.getPermissionNames());
        if (newPermissions.size() != request.getPermissionNames().size()) {
            throw new NotFoundException(SOME_PERMISSIONS_NOT_FOUND_MESSAGE);
        }

        // Thêm permissions mới vào role
        role.getPermissions().addAll(newPermissions);
        Role updatedRole = roleRepository.save(role);

        return mapToResponse(updatedRole);
    }

    @Override
    public RoleResponse removePermissionsFromRole(String roleName, PermissionsRequest request) {
        Role role = roleRepository.findByName(roleName).orElseThrow(() -> new NotFoundException(ROLE_NOT_FOUND_MESSAGE));

        // Kiểm tra xem role có các permissions cần xóa không
        Set<String> existingPermissionNames =
                role.getPermissions().stream().map(Permission::getName).collect(Collectors.toSet());

        if (!existingPermissionNames.containsAll(request.getPermissionNames())) {
            throw new NotFoundException("Some permissions not found in this role");
        }

        // Lọc ra các permissions cần giữ lại
        Set<Permission> updatedPermissions = role.getPermissions().stream()
                .filter(permission -> !request.getPermissionNames().contains(permission.getName()))
                .collect(Collectors.toSet());

        role.setPermissions(updatedPermissions);
        Role updatedRole = roleRepository.save(role);

        return mapToResponse(updatedRole);
    }
}