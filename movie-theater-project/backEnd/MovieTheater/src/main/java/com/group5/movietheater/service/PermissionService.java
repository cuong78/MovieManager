package com.group5.movietheater.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.group5.movietheater.dto.request.PermissionRequest;
import com.group5.movietheater.dto.response.PermissionResponse;

public interface PermissionService {
    PermissionResponse createPermission(PermissionRequest request);

    PermissionResponse updatePermission(String name, PermissionRequest request);

    Page<PermissionResponse> getAllPermissions(Pageable pageable);

    PermissionResponse getPermissionByName(String name);
}
