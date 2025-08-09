package com.group5.movietheater.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.group5.movietheater.dto.request.PermissionsRequest;
import com.group5.movietheater.dto.request.RoleRequest;
import com.group5.movietheater.dto.response.RoleResponse;

public interface RoleService {
    RoleResponse createRole(RoleRequest request);

    RoleResponse updateRole(String roleName, RoleRequest request);

    Page<RoleResponse> getAllRoles(Pageable pageable);

    RoleResponse getRoleByName(String name);

    void deleteRole(String name);

    void assignRoleToUser(Long userId, String roleName);

    void removeRoleFromUser(Long userId, String roleName);

    RoleResponse addPermissionsToRole(String roleName, PermissionsRequest request);

    RoleResponse removePermissionsFromRole(String roleName, PermissionsRequest request);
}
