package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.PermissionsRequest;
import com.group5.movietheater.dto.request.RoleRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.dto.response.RoleResponse;
import com.group5.movietheater.service.RoleService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@SecurityRequirement(name = "api")
@EnableMethodSecurity
@RequiredArgsConstructor
public class RoleController {
    
    // Constant to avoid duplicate literals
    private static final String PERM_ROLE_MANAGE = "hasAnyAuthority('ROLE_MANAGE')";
    
    private final RoleService roleService;

    @PostMapping
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> createRole(@Valid @RequestBody RoleRequest request) {
        RoleResponse response = roleService.createRole(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseObject(HttpStatus.CREATED.value(), "Role created successfully", response));
    }

    @PutMapping("/{name}")
    @PreAuthorize("hasRole('ROLE_MANAGE')")
    public ResponseEntity<ResponseObject> updateRole(
            @PathVariable String name, @Valid @RequestBody RoleRequest request) {
        RoleResponse response = roleService.updateRole(name, request);
        return ResponseEntity.ok()
                .body(new ResponseObject(HttpStatus.OK.value(), "Role updated successfully", response));
    }

    @GetMapping
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> getAllRoles(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Page<RoleResponse> response = roleService.getAllRoles(PageRequest.of(page, size));
        return ResponseEntity.ok()
                .body(new ResponseObject(HttpStatus.OK.value(), "Roles retrieved successfully", response));
    }

    @GetMapping("/{name}")
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> getRoleByName(@PathVariable String name) {
        RoleResponse response = roleService.getRoleByName(name);
        return ResponseEntity.ok()
                .body(new ResponseObject(HttpStatus.OK.value(), "Role retrieved successfully", response));
    }

    @DeleteMapping("/{name}")
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> deleteRole(@PathVariable String name) {
        roleService.deleteRole(name);
        return ResponseEntity.ok().body(new ResponseObject(HttpStatus.OK.value(), "Role deleted successfully", null));
    }

    @PostMapping("/assign")
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> assignRoleToUser(@RequestParam Long userId, @RequestParam String roleName) {
        roleService.assignRoleToUser(userId, roleName);
        return ResponseEntity.ok().body(new ResponseObject(HttpStatus.OK.value(), "Role assigned successfully", null));
    }

    @PostMapping("/remove")
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> removeRoleFromUser(@RequestParam Long userId, @RequestParam String roleName) {
        roleService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.ok().body(new ResponseObject(HttpStatus.OK.value(), "Role removed successfully", null));
    }

    @PostMapping("/{name}/permissions")
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> addPermissionsToRole(
            @PathVariable String name, @RequestBody PermissionsRequest request) {
        RoleResponse response = roleService.addPermissionsToRole(name, request);
        return ResponseEntity.ok()
                .body(new ResponseObject(HttpStatus.OK.value(), "Permissions added to role successfully", response));
    }

    @DeleteMapping("/{name}/permissions")
    @PreAuthorize(PERM_ROLE_MANAGE)
    public ResponseEntity<ResponseObject> removePermissionsFromRole(
            @PathVariable String name, @RequestBody PermissionsRequest request) {
        RoleResponse response = roleService.removePermissionsFromRole(name, request);
        return ResponseEntity.ok()
                .body(new ResponseObject(
                        HttpStatus.OK.value(), "Permissions removed from role successfully", response));
    }
}
