package com.group5.movietheater.serviceimpl;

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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceImplTest {
    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    // ============== CREATE ROLE TESTS ==============

    @Test
    void testCreateRole_WhenNameAlreadyExists_ShouldThrowConflictException() {
        // Arrange
        RoleRequest request = new RoleRequest("ADMIN", "Admin role", Set.of("READ", "WRITE"));

        when(roleRepository.existsByName("ADMIN")).thenReturn(true);

        // Act & Assert
        ConflictException ex = assertThrows(ConflictException.class, () ->
                roleService.createRole(request)
        );
        assertEquals("Role name already exists", ex.getMessage());

        verify(roleRepository, times(1)).existsByName("ADMIN");
        verify(permissionRepository, never()).findByNameIn(any());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testCreateRole_WhenSomePermissionsNotFound_ShouldThrowNotFoundException() {
        // Arrange
        RoleRequest request = new RoleRequest("MANAGER", "Manager role", Set.of("READ", "WRITE", "DELETE"));

        Set<Permission> foundPermissions = Set.of(
                createPermission("READ"),
                createPermission("WRITE")
                // DELETE not found
        );

        when(roleRepository.existsByName("MANAGER")).thenReturn(false);
        when(permissionRepository.findByNameIn(request.getPermissionNames())).thenReturn(foundPermissions);

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.createRole(request)
        );
        assertEquals("Some permissions not found", ex.getMessage());

        verify(roleRepository, times(1)).existsByName("MANAGER");
        verify(permissionRepository, times(1)).findByNameIn(request.getPermissionNames());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testCreateRole_WhenValidRequest_ShouldCreateAndReturnResponse() {
        // Arrange
        RoleRequest request = new RoleRequest("ADMIN", "Admin role", Set.of("READ", "WRITE"));

        Set<Permission> permissions = Set.of(
                createPermission("READ"),
                createPermission("WRITE")
        );

        Role savedRole = Role.builder()
                .name("ADMIN")
                .description("Admin role")
                .permissions(permissions)
                .build();

        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(savedRole, "createdAt", now);
        ReflectionTestUtils.setField(savedRole, "updatedAt", now);

        when(roleRepository.existsByName("ADMIN")).thenReturn(false);
        when(permissionRepository.findByNameIn(request.getPermissionNames())).thenReturn(permissions);
        when(roleRepository.save(any(Role.class))).thenReturn(savedRole);

        // Act
        RoleResponse response = roleService.createRole(request);

        // Assert
        assertNotNull(response);
        assertEquals("ADMIN", response.getName());
        assertEquals("Admin role", response.getDescription());
        assertEquals(Set.of("READ", "WRITE"), response.getPermissions());
        assertEquals(now, response.getCreatedAt());
        assertEquals(now, response.getUpdatedAt());

        verify(roleRepository, times(1)).existsByName("ADMIN");
        verify(permissionRepository, times(1)).findByNameIn(request.getPermissionNames());
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    // ============== UPDATE ROLE TESTS ==============

    @Test
    void testUpdateRole_WhenRoleNotFound_ShouldThrowNotFoundException() {
        // Arrange
        RoleRequest request = new RoleRequest("ADMIN", "Updated desc", Set.of("READ"));

        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.updateRole("UNKNOWN", request)
        );
        assertEquals("Role not found", ex.getMessage());

        verify(roleRepository, times(1)).findByName("UNKNOWN");
        verify(roleRepository, never()).existsByName(any());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testUpdateRole_WhenNewNameAlreadyExists_ShouldThrowConflictException() {
        // Arrange
        Role existingRole = createRole("ADMIN");
        RoleRequest request = new RoleRequest("MANAGER", "Updated desc", Set.of("READ"));

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(existingRole));
        when(roleRepository.existsByName("MANAGER")).thenReturn(true);

        // Act & Assert
        ConflictException ex = assertThrows(ConflictException.class, () ->
                roleService.updateRole("ADMIN", request)
        );
        assertEquals("New role name already exists", ex.getMessage());

        verify(roleRepository, times(1)).findByName("ADMIN");
        verify(roleRepository, times(1)).existsByName("MANAGER");
        verify(permissionRepository, never()).findByNameIn(any());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testUpdateRole_WhenSomePermissionsNotFound_ShouldThrowNotFoundException() {
        // Arrange
        Role existingRole = createRole("ADMIN");
        RoleRequest request = new RoleRequest("ADMIN", "Updated desc", Set.of("READ", "WRITE", "DELETE"));

        Set<Permission> foundPermissions = Set.of(
                createPermission("READ"),
                createPermission("WRITE")
                // DELETE not found
        );

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(existingRole));
        when(permissionRepository.findByNameIn(request.getPermissionNames())).thenReturn(foundPermissions);

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.updateRole("ADMIN", request)
        );
        assertEquals("Some permissions not found", ex.getMessage());

        verify(roleRepository, times(1)).findByName("ADMIN");
        verify(permissionRepository, times(1)).findByNameIn(request.getPermissionNames());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testUpdateRole_WhenNameUnchanged_ShouldUpdateSuccessfully() {
        // Arrange
        Role existingRole = createRole("ADMIN");
        RoleRequest request = new RoleRequest("ADMIN", "Updated description", Set.of("READ", "WRITE"));

        Set<Permission> permissions = Set.of(
                createPermission("READ"),
                createPermission("WRITE")
        );

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(existingRole));
        when(permissionRepository.findByNameIn(request.getPermissionNames())).thenReturn(permissions);
        when(roleRepository.save(any(Role.class))).thenReturn(existingRole);

        // Act
        RoleResponse response = roleService.updateRole("ADMIN", request);

        // Assert
        assertEquals("ADMIN", response.getName());
        assertEquals("Updated description", response.getDescription());
        assertEquals(Set.of("READ", "WRITE"), response.getPermissions());

        verify(roleRepository, times(1)).findByName("ADMIN");
        verify(roleRepository, never()).existsByName(any()); // Not checked when name unchanged
        verify(permissionRepository, times(1)).findByNameIn(request.getPermissionNames());
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    @Test
    void testUpdateRole_WhenNameChanged_ShouldUpdateSuccessfully() {
        // Arrange
        Role existingRole = createRole("ADMIN");
        RoleRequest request = new RoleRequest("SUPERADMIN", "Updated description", Set.of("READ"));

        Set<Permission> permissions = Set.of(createPermission("READ"));

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(existingRole));
        when(roleRepository.existsByName("SUPERADMIN")).thenReturn(false);
        when(permissionRepository.findByNameIn(request.getPermissionNames())).thenReturn(permissions);
        when(roleRepository.save(any(Role.class))).thenReturn(existingRole);

        // Act
        RoleResponse response = roleService.updateRole("ADMIN", request);

        // Assert
        assertEquals("SUPERADMIN", response.getName());
        assertEquals("Updated description", response.getDescription());
        assertEquals(Set.of("READ"), response.getPermissions());

        verify(roleRepository, times(1)).findByName("ADMIN");
        verify(roleRepository, times(1)).existsByName("SUPERADMIN");
        verify(permissionRepository, times(1)).findByNameIn(request.getPermissionNames());
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    // ============== GET ALL ROLES TESTS ==============

    @Test
    void testGetAllRoles_ShouldReturnPageOfResponses() {
        // Arrange
        Role role1 = Role.builder()
                .name("ADMIN")
                .description("Administrator")
                .permissions(Set.of(createPermission("READ")))
                .build();

        Role role2 = Role.builder()
                .name("MANAGER")
                .description("Manager role")
                .permissions(Set.of(createPermission("WRITE")))
                .build();

        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(role1, "createdAt", now);
        ReflectionTestUtils.setField(role1, "updatedAt", now);
        ReflectionTestUtils.setField(role2, "createdAt", now);
        ReflectionTestUtils.setField(role2, "updatedAt", now);

        Pageable pageable = PageRequest.of(0, 2);
        Page<Role> rolePage = new PageImpl<>(List.of(role1, role2));

        when(roleRepository.findAll(pageable)).thenReturn(rolePage);

        // Act
        Page<RoleResponse> responsePage = roleService.getAllRoles(pageable);

        // Assert
        assertEquals(2, responsePage.getContent().size());

        RoleResponse admin = responsePage.getContent().get(0);
        assertEquals("ADMIN", admin.getName());
        assertEquals("Administrator", admin.getDescription());
        assertEquals(Set.of("READ"), admin.getPermissions());

        RoleResponse manager = responsePage.getContent().get(1);
        assertEquals("MANAGER", manager.getName());
        assertEquals("Manager role", manager.getDescription());
        assertEquals(Set.of("WRITE"), manager.getPermissions());

        verify(roleRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetAllRoles_WhenEmpty_ShouldReturnEmptyPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Role> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(roleRepository.findAll(pageable)).thenReturn(emptyPage);

        // Act
        Page<RoleResponse> result = roleService.getAllRoles(pageable);

        // Assert
        assertEquals(0, result.getContent().size());
        assertEquals(0, result.getTotalElements());

        verify(roleRepository, times(1)).findAll(pageable);
    }

    // ============== GET ROLE BY NAME TESTS ==============

    @Test
    void testGetRoleByName_WhenExists_ShouldReturnResponse() {
        // Arrange
        Role role = Role.builder()
                .name("ADMIN")
                .description("Admin role")
                .permissions(Set.of(createPermission("READ")))
                .build();

        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(role, "createdAt", now);
        ReflectionTestUtils.setField(role, "updatedAt", now);

        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(role));

        // Act
        RoleResponse response = roleService.getRoleByName("ADMIN");

        // Assert
        assertNotNull(response);
        assertEquals("ADMIN", response.getName());
        assertEquals("Admin role", response.getDescription());
        assertEquals(Set.of("READ"), response.getPermissions());
        assertEquals(now, response.getCreatedAt());
        assertEquals(now, response.getUpdatedAt());

        verify(roleRepository, times(1)).findByName("ADMIN");
    }

    @Test
    void testGetRoleByName_WhenNotFound_ShouldThrowNotFoundException() {
        // Arrange
        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.getRoleByName("UNKNOWN"));
        assertEquals("Role not found", ex.getMessage());

        verify(roleRepository, times(1)).findByName("UNKNOWN");
    }

    // ============== DELETE ROLE TESTS ==============

    @Test
    void testDeleteRole_WhenRoleNotFound_ShouldThrowNotFoundException() {
        // Arrange
        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.deleteRole("UNKNOWN"));
        assertEquals("Role not found", ex.getMessage());

        verify(roleRepository, times(1)).findByName("UNKNOWN");
        verify(userRepository, never()).countByRolesContaining(any());
        verify(roleRepository, never()).delete(any());
    }

    @Test
    void testDeleteRole_WhenRoleHasUsers_ShouldThrowConflictException() {
        // Arrange
        Role role = createRole("MANAGER");

        when(roleRepository.findByName("MANAGER")).thenReturn(Optional.of(role));
        when(userRepository.countByRolesContaining(role)).thenReturn(5L);

        // Act & Assert
        ConflictException ex = assertThrows(ConflictException.class, () ->
                roleService.deleteRole("MANAGER"));
        assertEquals("Cannot delete role assigned to 5 users", ex.getMessage());

        verify(roleRepository, times(1)).findByName("MANAGER");
        verify(userRepository, times(1)).countByRolesContaining(role);
        verify(roleRepository, never()).delete(any());
    }

    @Test
    void testDeleteRole_WhenRoleHasNoUsers_ShouldDeleteSuccessfully() {
        // Arrange
        Role role = createRole("EMPLOYEE");

        when(roleRepository.findByName("EMPLOYEE")).thenReturn(Optional.of(role));
        when(userRepository.countByRolesContaining(role)).thenReturn(0L);

        // Act
        roleService.deleteRole("EMPLOYEE");

        // Assert
        verify(roleRepository, times(1)).findByName("EMPLOYEE");
        verify(userRepository, times(1)).countByRolesContaining(role);
        verify(roleRepository, times(1)).delete(role);
    }

    // ============== ASSIGN ROLE TO USER TESTS ==============

    @Test
    void testAssignRoleToUser_WhenUserNotFound_ShouldThrowNotFoundException() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.assignRoleToUser(1L, "ADMIN"));
        assertEquals("User not found", ex.getMessage());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, never()).findByName(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testAssignRoleToUser_WhenRoleNotFound_ShouldThrowNotFoundException() {
        // Arrange
        User user = createUser(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.assignRoleToUser(1L, "ADMIN"));
        assertEquals("Role not found", ex.getMessage());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, times(1)).findByName("ADMIN");
        verify(userRepository, never()).save(any());
    }

    @Test
    void testAssignRoleToUser_WhenValidRequest_ShouldAssignSuccessfully() {
        // Arrange
        User user = createUser(1L);
        Role role = createRole("EMPLOYEE");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("EMPLOYEE")).thenReturn(Optional.of(role));

        // Act
        roleService.assignRoleToUser(1L, "EMPLOYEE");

        // Assert
        assertTrue(user.getRoles().contains(role));

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, times(1)).findByName("EMPLOYEE");
        verify(userRepository, times(1)).save(user);
    }

    // ============== REMOVE ROLE FROM USER TESTS ==============

    @Test
    void testRemoveRoleFromUser_WhenUserNotFound_ShouldThrowNotFoundException() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.removeRoleFromUser(1L, "ADMIN"));
        assertEquals("User not found", ex.getMessage());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, never()).findByName(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testRemoveRoleFromUser_WhenRoleNotFound_ShouldThrowNotFoundException() {
        // Arrange
        User user = createUser(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.removeRoleFromUser(1L, "ADMIN"));
        assertEquals("Role not found", ex.getMessage());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, times(1)).findByName("ADMIN");
        verify(userRepository, never()).save(any());
    }

    @Test
    void testRemoveRoleFromUser_WhenValidRequest_ShouldRemoveSuccessfully() {
        // Arrange
        Role role = createRole("EMPLOYEE");
        User user = createUser(1L);
        user.getRoles().add(role);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("EMPLOYEE")).thenReturn(Optional.of(role));

        // Act
        roleService.removeRoleFromUser(1L, "EMPLOYEE");

        // Assert
        assertFalse(user.getRoles().contains(role));

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, times(1)).findByName("EMPLOYEE");
        verify(userRepository, times(1)).save(user);
    }

    // ============== ADD PERMISSIONS TO ROLE TESTS ==============

    @Test
    void testAddPermissionsToRole_WhenRoleNotFound_ShouldThrowNotFoundException() {
        // Arrange
        PermissionsRequest request = new PermissionsRequest(Set.of("READ"));

        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.addPermissionsToRole("UNKNOWN", request));
        assertEquals("Role not found", ex.getMessage());

        verify(roleRepository, times(1)).findByName("UNKNOWN");
        verify(permissionRepository, never()).findByNameIn(any());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testAddPermissionsToRole_WhenSomePermissionsNotFound_ShouldThrowNotFoundException() {
        // Arrange
        Role role = createRole("MANAGER");
        PermissionsRequest request = new PermissionsRequest(Set.of("READ", "WRITE", "DELETE"));

        Set<Permission> foundPermissions = Set.of(
                createPermission("READ"),
                createPermission("WRITE")
                // DELETE not found
        );

        when(roleRepository.findByName("MANAGER")).thenReturn(Optional.of(role));
        when(permissionRepository.findByNameIn(request.getPermissionNames())).thenReturn(foundPermissions);

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.addPermissionsToRole("MANAGER", request));
        assertEquals("Some permissions not found", ex.getMessage());

        verify(roleRepository, times(1)).findByName("MANAGER");
        verify(permissionRepository, times(1)).findByNameIn(request.getPermissionNames());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testAddPermissionsToRole_WhenValidRequest_ShouldAddSuccessfully() {
        // Arrange
        Role role = createRole("MANAGER");
        role.setPermissions(new HashSet<>(Set.of(createPermission("READ"))));

        PermissionsRequest request = new PermissionsRequest(Set.of("WRITE", "DELETE"));

        Set<Permission> newPermissions = Set.of(
                createPermission("WRITE"),
                createPermission("DELETE")
        );

        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(role, "createdAt", now);
        ReflectionTestUtils.setField(role, "updatedAt", now);

        when(roleRepository.findByName("MANAGER")).thenReturn(Optional.of(role));
        when(permissionRepository.findByNameIn(request.getPermissionNames())).thenReturn(newPermissions);
        when(roleRepository.save(any(Role.class))).thenReturn(role);

        // Act
        RoleResponse response = roleService.addPermissionsToRole("MANAGER", request);

        // Assert
        assertEquals("MANAGER", response.getName());
        assertEquals(Set.of("READ", "WRITE", "DELETE"), response.getPermissions());

        verify(roleRepository, times(1)).findByName("MANAGER");
        verify(permissionRepository, times(1)).findByNameIn(request.getPermissionNames());
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    // ============== REMOVE PERMISSIONS FROM ROLE TESTS ==============

    @Test
    void testRemovePermissionsFromRole_WhenRoleNotFound_ShouldThrowNotFoundException() {
        // Arrange
        PermissionsRequest request = new PermissionsRequest(Set.of("READ"));

        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.removePermissionsFromRole("UNKNOWN", request));
        assertEquals("Role not found", ex.getMessage());

        verify(roleRepository, times(1)).findByName("UNKNOWN");
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testRemovePermissionsFromRole_WhenSomePermissionsNotInRole_ShouldThrowNotFoundException() {
        // Arrange
        Role role = createRole("MANAGER");
        role.setPermissions(new HashSet<>(Set.of(createPermission("READ"))));

        PermissionsRequest request = new PermissionsRequest(Set.of("READ", "DELETE")); // DELETE not in role

        when(roleRepository.findByName("MANAGER")).thenReturn(Optional.of(role));

        // Act & Assert
        NotFoundException ex = assertThrows(NotFoundException.class, () ->
                roleService.removePermissionsFromRole("MANAGER", request));
        assertEquals("Some permissions not found in this role", ex.getMessage());

        verify(roleRepository, times(1)).findByName("MANAGER");
        verify(roleRepository, never()).save(any());
    }

    @Test
    void testRemovePermissionsFromRole_WhenValidRequest_ShouldRemoveSuccessfully() {
        // Arrange
        Role role = createRole("MANAGER");
        role.setPermissions(new HashSet<>(Set.of(
                createPermission("READ"),
                createPermission("WRITE"),
                createPermission("DELETE")
        )));

        PermissionsRequest request = new PermissionsRequest(Set.of("WRITE", "DELETE"));

        LocalDateTime now = LocalDateTime.now();
        ReflectionTestUtils.setField(role, "createdAt", now);
        ReflectionTestUtils.setField(role, "updatedAt", now);

        when(roleRepository.findByName("MANAGER")).thenReturn(Optional.of(role));
        when(roleRepository.save(any(Role.class))).thenReturn(role);

        // Act
        RoleResponse response = roleService.removePermissionsFromRole("MANAGER", request);

        // Assert
        assertEquals("MANAGER", response.getName());
        assertEquals(Set.of("READ"), response.getPermissions());

        verify(roleRepository, times(1)).findByName("MANAGER");
        verify(roleRepository, times(1)).save(any(Role.class));
    }

    // ============== HELPER METHODS ==============

    private Permission createPermission(String name) {
        return Permission.builder()
                .name(name)
                .code(name + "_CODE")
                .description(name + " permission")
                .build();
    }

    private Role createRole(String name) {
        return Role.builder()
                .name(name)
                .description(name + " role")
                .permissions(new HashSet<>())
                .build();
    }

    private User createUser(Long id) {
        User user = new User();
        ReflectionTestUtils.setField(user, "userId", id);
        ReflectionTestUtils.setField(user, "roles", new HashSet<>());
        return user;
    }
}
