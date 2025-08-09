package com.group5.movietheater.serviceimpl;

import java.util.Optional;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.group5.movietheater.dto.request.PermissionRequest;
import com.group5.movietheater.dto.response.PermissionResponse;
import com.group5.movietheater.entity.Permission;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.PermissionRepository;
import com.group5.movietheater.service.PermissionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PermissionServiceImpl implements PermissionService {
    private final PermissionRepository permissionRepository;

    @Override
    public PermissionResponse createPermission(PermissionRequest request) {
        if (permissionRepository.existsByName(request.getName())) {
            throw new ConflictException("Permission name already exists");
        }
        if (permissionRepository.existsByCode(request.getCode())) {
            throw new ConflictException("Permission code already exists");
        }

        Permission permission = Permission.builder()
                .name(request.getName())
                .code(request.getCode()) // This is the immutable identifier
                .description(request.getDescription())
                .build();

        Permission savedPermission = permissionRepository.save(permission);
        return mapToResponse(savedPermission);
    }

    @Override
    public PermissionResponse updatePermission(String name, PermissionRequest request) {
        // Sửa lại phần ép kiểu không cần thiết
        Permission permission = (Permission)
                permissionRepository.findByName(name).orElseThrow(() -> new NotFoundException("Permission not found"));

        // Kiểm tra trùng tên (chỉ khi tên thay đổi)
        if (!permission.getName().equals(request.getName())) {
            if (permissionRepository.existsByName(request.getName())) {
                throw new ConflictException("New permission name already exists");
            }
            permission.setName(request.getName());
        }

        permission.setDescription(request.getDescription());

        return mapToResponse(permission);
    }

    @Override
    public Page<PermissionResponse> getAllPermissions(Pageable pageable) {
        return permissionRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public PermissionResponse getPermissionByName(String name) {
        Optional<Object> permissionOpt = permissionRepository.findByName(name);

        if (permissionOpt.isPresent()) {
            return mapToResponse((Permission) permissionOpt.get());
        } else {
            throw new NotFoundException("Permission not found");
        }
    }

    // Đảm bảo mapToResponse method có đúng signature
    private PermissionResponse mapToResponse(Permission permission) {
        return PermissionResponse.builder()
                .id(permission.getId())
                .name(permission.getName())
                .code(permission.getCode())
                .description(permission.getDescription())
                .createdAt(permission.getCreatedAt())
                .updatedAt(permission.getUpdatedAt())
                .build();
    }
}
