package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.PermissionRequest;
import com.group5.movietheater.dto.response.PermissionResponse;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.PermissionService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/permissions")
@SecurityRequirement(name = "api")
@RequiredArgsConstructor
public class PermissionController {
    
    // Constant to avoid duplicate literals
    private static final String PERM_PERMISSION_MANAGE = "hasAnyAuthority('PERMISSION_MANAGE')";
    
    private final PermissionService permissionService;

    @PostMapping
    @PreAuthorize(PERM_PERMISSION_MANAGE)
    public ResponseEntity<ResponseObject> createPermission(@Valid @RequestBody PermissionRequest request) {
        PermissionResponse response = permissionService.createPermission(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseObject(HttpStatus.CREATED.value(), "Permission created successfully", response));
    }

    @PutMapping("/{name}")
    @PreAuthorize(PERM_PERMISSION_MANAGE)
    public ResponseEntity<ResponseObject> updatePermission(
            @PathVariable String name, @Valid @RequestBody PermissionRequest request) {
        PermissionResponse response = permissionService.updatePermission(name, request);
        return ResponseEntity.ok()
                .body(new ResponseObject(HttpStatus.OK.value(), "Permission updated successfully", response));
    }

    @GetMapping
    @PreAuthorize(PERM_PERMISSION_MANAGE)
    public ResponseEntity<ResponseObject> getAllPermissions(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Page<PermissionResponse> response = permissionService.getAllPermissions(PageRequest.of(page, size));
        return ResponseEntity.ok()
                .body(new ResponseObject(HttpStatus.OK.value(), "Permissions retrieved successfully", response));
    }

    @GetMapping("/{name}")
    @PreAuthorize(PERM_PERMISSION_MANAGE)
    public ResponseEntity<ResponseObject> getPermissionByName(@PathVariable String name) {
        PermissionResponse response = permissionService.getPermissionByName(name);
        return ResponseEntity.ok()
                .body(new ResponseObject(HttpStatus.OK.value(), "Permission retrieved successfully", response));
    }
}
