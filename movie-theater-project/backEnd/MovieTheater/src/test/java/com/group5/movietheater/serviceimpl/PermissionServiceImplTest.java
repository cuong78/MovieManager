 package com.group5.movietheater.serviceimpl;

import com.group5.movietheater.dto.request.PermissionRequest;
import com.group5.movietheater.dto.response.PermissionResponse;
import com.group5.movietheater.entity.Permission;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.repository.PermissionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PermissionServiceImplTest {
    @Mock
    private PermissionRepository permissionRepository;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    // ============== CREATE PERMISSION TESTS ==============

    @Test
    void testCreatePermission_WhenNameAlreadyExists_ShouldThrowConflictException() {
        // Arrange
        PermissionRequest request = PermissionRequest.builder()
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("Read user information")
                .build();

        when(permissionRepository.existsByName("USER_READ")).thenReturn(true);

        // Act & Assert
        ConflictException ex = assertThrows(ConflictException.class, () ->
                permissionService.createPermission(request)
        );
        assertEquals("Permission name already exists", ex.getMessage());

        verify(permissionRepository, times(1)).existsByName("USER_READ");
        verify(permissionRepository, never()).existsByCode(any());
        verify(permissionRepository, never()).save(any());
    }

    @Test
    void testCreatePermission_WhenCodeAlreadyExists_ShouldThrowConflictException() {
        // Arrange
        PermissionRequest request = PermissionRequest.builder()
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("Read user information")
                .build();

        when(permissionRepository.existsByName("USER_READ")).thenReturn(false);
        when(permissionRepository.existsByCode("USER_READ_CODE")).thenReturn(true);

        // Act & Assert
        ConflictException ex = assertThrows(ConflictException.class, () ->
                permissionService.createPermission(request)
        );
        assertEquals("Permission code already exists", ex.getMessage());

        verify(permissionRepository, times(1)).existsByName("USER_READ");
        verify(permissionRepository, times(1)).existsByCode("USER_READ_CODE");
        verify(permissionRepository, never()).save(any());
    }

    @Test
    void testCreatePermission_WhenNameAndCodeDoNotExist_ShouldCreateAndReturnResponse() {
        // Arrange
        PermissionRequest request = PermissionRequest.builder()
                .name("USER_CREATE")
                .code("USER_CREATE_CODE")
                .description("Create new user")
                .build();

        when(permissionRepository.existsByName("USER_CREATE")).thenReturn(false);
        when(permissionRepository.existsByCode("USER_CREATE_CODE")).thenReturn(false);

        Permission savedPermission = Permission.builder()
                .id(1L)
                .name("USER_CREATE")
                .code("USER_CREATE_CODE")
                .description("Create new user")
                .build();
        
        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(savedPermission, "createdAt", now);
        ReflectionTestUtils.setField(savedPermission, "updatedAt", now);

        when(permissionRepository.save(any(Permission.class))).thenReturn(savedPermission);

        // Act
        PermissionResponse response = permissionService.createPermission(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("USER_CREATE", response.getName());
        assertEquals("USER_CREATE_CODE", response.getCode());
        assertEquals("Create new user", response.getDescription());
        assertEquals(now, response.getCreatedAt());
        assertEquals(now, response.getUpdatedAt());

        verify(permissionRepository, times(1)).existsByName("USER_CREATE");
        verify(permissionRepository, times(1)).existsByCode("USER_CREATE_CODE");
        verify(permissionRepository, times(1)).save(any(Permission.class));
    }

    // ============== UPDATE PERMISSION TESTS ==============

    @Test
    void testUpdatePermission_WhenNotFound_ShouldThrowNotFoundException() {
        // Arrange
        PermissionRequest request = PermissionRequest.builder()
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("desc")
                .build();

        when(permissionRepository.findByName("USER_READ")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                permissionService.updatePermission("USER_READ", request)
        );
        assertEquals("Permission not found", ex.getMessage());

        verify(permissionRepository, times(1)).findByName("USER_READ");
        verify(permissionRepository, never()).existsByName(any());
    }

    @Test
    void testUpdatePermission_WhenNameUnchanged_ShouldUpdateDescriptionOnly() {
        // Arrange
        Permission existing = Permission.builder()
                .id(1L)
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("Old desc")
                .build();
        
        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(existing, "createdAt", now);
        ReflectionTestUtils.setField(existing, "updatedAt", now);

        when(permissionRepository.findByName("USER_READ")).thenReturn(Optional.of(existing));

        PermissionRequest request = PermissionRequest.builder()
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("New desc")
                .build();

        // Act
        PermissionResponse response = permissionService.updatePermission("USER_READ", request);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("USER_READ", response.getName());
        assertEquals("USER_READ_CODE", response.getCode());
        assertEquals("New desc", response.getDescription());
        assertEquals("New desc", existing.getDescription()); // Verify entity was updated

        verify(permissionRepository, times(1)).findByName("USER_READ");
        verify(permissionRepository, never()).existsByName(any());
    }

    @Test
    void testUpdatePermission_WhenNewNameExists_ShouldThrowConflictException() {
        // Arrange
        Permission existing = Permission.builder()
                .id(1L)
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("Old desc")
                .build();

        when(permissionRepository.findByName("USER_READ")).thenReturn(Optional.of(existing));
        when(permissionRepository.existsByName("USER_WRITE")).thenReturn(true);

        PermissionRequest request = PermissionRequest.builder()
                .name("USER_WRITE")
                .code("USER_WRITE_CODE")
                .description("Updated desc")
                .build();

        // Act & Assert
        ConflictException ex = assertThrows(ConflictException.class, () ->
                permissionService.updatePermission("USER_READ", request)
        );
        assertEquals("New permission name already exists", ex.getMessage());

        verify(permissionRepository).findByName("USER_READ");
        verify(permissionRepository).existsByName("USER_WRITE");
    }

    @Test
    void testUpdatePermission_WhenNewNameAvailable_ShouldUpdateNameAndDescription() {
        // Arrange
        Permission existing = Permission.builder()
                .id(1L)
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("Old desc")
                .build();
        
        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(existing, "createdAt", now);
        ReflectionTestUtils.setField(existing, "updatedAt", now);

        when(permissionRepository.findByName("USER_READ")).thenReturn(Optional.of(existing));
        when(permissionRepository.existsByName("USER_WRITE")).thenReturn(false);

        PermissionRequest request = PermissionRequest.builder()
                .name("USER_WRITE")
                .code("USER_WRITE_CODE")
                .description("New desc")
                .build();

        // Act
        PermissionResponse response = permissionService.updatePermission("USER_READ", request);

        // Assert
        assertEquals(1L, response.getId());
        assertEquals("USER_WRITE", response.getName());
        assertEquals("USER_READ_CODE", response.getCode()); // Code should not change
        assertEquals("New desc", response.getDescription());
        assertEquals("USER_WRITE", existing.getName()); // Verify entity was updated
        assertEquals("New desc", existing.getDescription());

        verify(permissionRepository).findByName("USER_READ");
        verify(permissionRepository).existsByName("USER_WRITE");
    }

    // ============== GET ALL PERMISSIONS TESTS ==============

    @Test
    void testGetAllPermissions_ShouldReturnPageOfResponses() {
        // Arrange
        Permission permission1 = Permission.builder()
                .id(1L)
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("Read user")
                .build();
        
        Permission permission2 = Permission.builder()
                .id(2L)
                .name("USER_WRITE")
                .code("USER_WRITE_CODE")
                .description("Write user")
                .build();

        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(permission1, "createdAt", now);
        ReflectionTestUtils.setField(permission1, "updatedAt", now);
        ReflectionTestUtils.setField(permission2, "createdAt", now);
        ReflectionTestUtils.setField(permission2, "updatedAt", now);

        List<Permission> permissionList = List.of(permission1, permission2);
        Pageable pageable = PageRequest.of(0, 2);
        Page<Permission> permissionPage = new PageImpl<>(permissionList, pageable, permissionList.size());

        when(permissionRepository.findAll(pageable)).thenReturn(permissionPage);

        // Act
        Page<PermissionResponse> result = permissionService.getAllPermissions(pageable);

        // Assert
        assertEquals(2, result.getContent().size());
        assertEquals("USER_READ", result.getContent().get(0).getName());
        assertEquals("USER_READ_CODE", result.getContent().get(0).getCode());
        assertEquals("USER_WRITE", result.getContent().get(1).getName());
        assertEquals("USER_WRITE_CODE", result.getContent().get(1).getCode());

        verify(permissionRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetAllPermissions_WhenEmpty_ShouldReturnEmptyPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Permission> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(permissionRepository.findAll(pageable)).thenReturn(emptyPage);

        // Act
        Page<PermissionResponse> result = permissionService.getAllPermissions(pageable);

        // Assert
        assertEquals(0, result.getContent().size());
        assertEquals(0, result.getTotalElements());

        verify(permissionRepository, times(1)).findAll(pageable);
    }

    // ============== GET PERMISSION BY NAME TESTS ==============

    @Test
    void testGetPermissionByName_WhenExists_ShouldReturnResponse() {
        // Arrange
        Permission permission = Permission.builder()
                .id(1L)
                .name("USER_READ")
                .code("USER_READ_CODE")
                .description("Read user")
                .build();
        
        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(permission, "createdAt", now);
        ReflectionTestUtils.setField(permission, "updatedAt", now);

        when(permissionRepository.findByName("USER_READ"))
                .thenReturn(Optional.of(permission));

        // Act
        PermissionResponse response = permissionService.getPermissionByName("USER_READ");

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("USER_READ", response.getName());
        assertEquals("USER_READ_CODE", response.getCode());
        assertEquals("Read user", response.getDescription());
        assertEquals(now, response.getCreatedAt());
        assertEquals(now, response.getUpdatedAt());

        verify(permissionRepository, times(1)).findByName("USER_READ");
    }

    @Test
    void testGetPermissionByName_WhenNotFound_ShouldThrowNotFoundException() {
        // Arrange
        when(permissionRepository.findByName("UNKNOWN"))
                .thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                permissionService.getPermissionByName("UNKNOWN"));
        assertEquals("Permission not found", ex.getMessage());

        verify(permissionRepository, times(1)).findByName("UNKNOWN");
    }
}
